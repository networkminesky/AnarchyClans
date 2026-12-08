package anarchy.minesky.config;

import anarchy.minesky.AnarchyClans;
import anarchy.minesky.utils.Utils;
import org.bukkit.configuration.file.FileConfiguration;

public class Config {
    public static String MongoUri;
    public static String StorageDatabase;
    public static double ClanPrice;
    public static int TagLimit;
    public static int NameLimit;
    public static double InvitePrice;
    public static int InviteDuration;

    public static void loadConfig() {
        FileConfiguration config = AnarchyClans.getInstance().getConfig();

        MongoUri = getString(config, "mongodb.uri");
        StorageDatabase = getString(config, "mongodb.storage-database");
        ClanPrice = config.getDouble("clan.price", 0);
        TagLimit = config.getInt("clan.tag-limit", 4);
        NameLimit = config.getInt("clan.name-limit", 24);
        InvitePrice = config.getDouble("clan.invite.price", 0);
        InviteDuration = config.getInt("clan.invite.duration", 0);

        config.addDefault("clan.price", 0.0);
        config.addDefault("clan.tag-limit", 4);
        config.addDefault("clan.name-limit", 24);
        config.addDefault("clan.invite.price", 0.0);
        config.addDefault("clan.invite.duration", 0);

        config.options().copyDefaults(true);
        AnarchyClans.getInstance().saveConfig();
    }

    private static String getString(FileConfiguration config, String path) {
        return Utils.c(config.getString(path, "&cNão foi possível localizar a chave &f" + path + " &cem config.yml."));
    }
}
