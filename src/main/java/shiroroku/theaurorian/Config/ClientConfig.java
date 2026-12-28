package shiroroku.theaurorian.Config;

//? if <1.21 {
import net.minecraftforge.common.ForgeConfigSpec;
//?} else {
import net.neoforged.neoforge.common.ModConfigSpec;
//?}

public class ClientConfig {

//? if <1.21 {
    public static final ForgeConfigSpec config;
//?} else {
    public static final ModConfigSpec config;
//?}

//? if <1.21 {
    public static final ForgeConfigSpec.ConfigValue<Boolean> enable_auroras;
//?} else {
    public static final ModConfigSpec.ConfigValue<Boolean> enable_auroras;
//?}

    static {
//? if <1.21 {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
//?} else {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
//?}
        enable_auroras = builder.define("enable_auroras", true);
        config = builder.build();
    }
}
