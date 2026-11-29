package bikerdbmid.soulbound.components.content.powers;

import bikerdbmid.soulbound.api.content.EDistType;
import bikerdbmid.soulbound.components.content.powers.custom.*;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.*;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class ModPowers {
    private static final Map<String, Power> powerMap = new HashMap<>();

    public static Power ICE_ARMOR = register(new IceArmorPower(EDistType.HIGH, "ice_armor", 40));
    public static Power DASH = register(new DashPower("dash", 2400));
    public static Power FROSTWALKER = register(new FrostWalkerPower("frostwalker"));
    public static Power MANGROVE_SHIELD = register(new MangroveShieldPower("mangrove_shield", 600));
    public static Power COOK = register(new CookPower("cook", 12000));
    public static Power THUNDER = register(new ThunderPower("thunder", 40));

    public static void init() {}

    private static Power register(Power power) {
        powerMap.put(power.id, power);
        return power;
    }

    public static @Nullable Power getPower(String id) {
        return powerMap.get(id);
    }
}