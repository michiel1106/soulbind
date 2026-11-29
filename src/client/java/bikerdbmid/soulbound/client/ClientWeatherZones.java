package bikerdbmid.soulbound.client;

import bikerdbmid.soulbound.networking.WeatherZonesPayload;
import net.fabricmc.fabric.api.client.networking.v1.*;

import java.util.List;

public class ClientWeatherZones {
    private static volatile List<WeatherZonesPayload.Zone> zones = List.of();

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(WeatherZonesPayload.TYPE,
                (payload, context) -> zones = payload.zones());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> zones = List.of());
    }

    public static int modeAt(int blockX, int blockZ) {
        int cx = blockX >> 4, cz = blockZ >> 4;
        int result = -1;
        for (WeatherZonesPayload.Zone z : zones) {
            if (Math.abs(z.cx() - cx) > 1 || Math.abs(z.cz() - cz) > 1) continue;
            if (z.rain()) return 1;
            result = 0;
        }
        return result;
    }
}