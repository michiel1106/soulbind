package bikerdbmid.soulbound.networking;

import bikerdbmid.soulbound.SoulBound;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record WeatherZonesPayload(List<Zone> zones) implements CustomPacketPayload {
    public record Zone(int cx, int cz, boolean rain) {}

    public static final Type<WeatherZonesPayload> TYPE = new Type<>(SoulBound.id("weather_zones"));

    public static final StreamCodec<RegistryFriendlyByteBuf, WeatherZonesPayload> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.zones.size());
                for (Zone z : p.zones) {
                    buf.writeInt(z.cx);
                    buf.writeInt(z.cz);
                    buf.writeBoolean(z.rain);
                }
            },
            buf -> {
                int n = buf.readVarInt();
                List<Zone> list = new ArrayList<>(n);
                for (int i = 0; i < n; i++) list.add(new Zone(buf.readInt(), buf.readInt(), buf.readBoolean()));
                return new WeatherZonesPayload(list);
            });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}