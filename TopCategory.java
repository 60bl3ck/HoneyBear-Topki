package pl.blackcode.honeybeartopki.gui;

import org.bukkit.Material;

public enum TopCategory {

    PLAYTIME(
            "playtime",
            "Czas gry",
            Material.CLOCK,
            "<#FFD35C><bold>ᴄᴢᴀꜱ ɢʀʏ",
            "<gray>Ranking graczy z największym czasem gry."
    ),

    MOB_KILLS(
            "mob_kills",
            "Zabite moby",
            Material.IRON_SWORD,
            "<#ff9d47><bold>ᴢᴀʙɪᴛᴇ ᴍᴏʙʏ",
            "<gray>Ranking graczy, którzy zabili najwięcej mobów."
    ),

    DEATHS(
            "deaths",
            "Śmierci",
            Material.SKELETON_SKULL,
            "<#ff4d4d><bold>ꜱᴍɪᴇʀᴄɪ",
            "<gray>Ranking graczy z największą liczbą śmierci."
    ),

    RICHEST(
            "richest",
            "Najbogatsi",
            Material.DIAMOND,
            "<#38ffe4><bold>ɴᴀᴊʙᴏɢᴀᴛꜱɪ",
            "<gray>Ranking graczy z największym saldem."
    ),

    DISTANCE(
            "distance",
            "Przebyty dystans",
            Material.LEATHER_BOOTS,
            "<#7DFF26><bold>ᴘʀᴢᴇʙʏᴛʏ ᴅʏꜱᴛᴀɴꜱ",
            "<gray>Ranking graczy z największym przebytym dystansem."
    ),

    MAX_LEVEL(
            "max_level",
            "Największy lvl",
            Material.EXPERIENCE_BOTTLE,
            "<#A875FF><bold>ɴᴀᴊᴡɪᴇᴋꜱᴢʏ ʟᴠʟ",
            "<gray>Ranking graczy z największym zapisanym poziomem XP."
    );

    private final String id;
    private final String displayName;
    private final Material material;
    private final String itemName;
    private final String description;

    TopCategory(String id, String displayName, Material material, String itemName, String description) {
        this.id = id;
        this.displayName = displayName;
        this.material = material;
        this.itemName = itemName;
        this.description = description;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public Material material() {
        return material;
    }

    public String itemName() {
        return itemName;
    }

    public String description() {
        return description;
    }

    public static TopCategory fromId(String id) {
        for (TopCategory category : values()) {
            if (category.id.equalsIgnoreCase(id)) {
                return category;
            }
        }

        return null;
    }
}