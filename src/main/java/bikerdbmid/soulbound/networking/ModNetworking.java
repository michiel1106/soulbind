package bikerdbmid.soulbound.networking;

import bikerdbmid.soulbound.components.*;
import bikerdbmid.soulbound.components.IComponents.*;
import bikerdbmid.soulbound.components.content.buffs.*;
import bikerdbmid.soulbound.components.content.debuffs.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.server.level.*;

import java.util.*;

public class ModNetworking {

    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(ActivatePowerPayload.TYPE, ActivatePowerPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CooldownAmountPayload.TYPE, CooldownAmountPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(WeatherZonesPayload.TYPE, WeatherZonesPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ActivatePowerPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                ModComponents.SOULDATA.get(player).activatePower();
            });
        });


        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;

            for (ServerLevel level : server.getAllLevels()) {
                List<ServerPlayer> players = level.players();
                if (players.isEmpty()) continue;

                List<WeatherZonesPayload.Zone> zones = new ArrayList<>();
                for (ServerPlayer p : players) {
                    ISoulDataComponent soul = ModComponents.SOULDATA.get(p);
                    boolean rain = soul.isDebuffActive(ModDebuffs.RAINING_LOW)
                            || soul.isDebuffActive(ModDebuffs.RAINING_MEDIUM)
                            || soul.isDebuffActive(ModDebuffs.RAINING_HIGH);
                    boolean clear = soul.isBuffActive(ModBuffs.CLEAR_WEATHER_3x3_CHUNKS)
                            || soul.isBuffActive(ModBuffs.MOBS_IGNORE_RAIN);
                    if (rain || clear) zones.add(new WeatherZonesPayload.Zone(p.getBlockX() >> 4, p.getBlockZ() >> 4, rain));
                }

                WeatherZonesPayload payload = new WeatherZonesPayload(zones);
                for (ServerPlayer p : players) ServerPlayNetworking.send(p, payload);
            }
        });
    }

}
