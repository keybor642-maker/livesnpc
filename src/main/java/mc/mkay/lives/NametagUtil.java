package mc.mkay.lives;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class NametagUtil {

    public static void updateNametag(Player player, LivesManager manager) {
        int lives = manager.getLives(player);

        NamedTextColor color;
        if (lives >= 3) color = NamedTextColor.GREEN;
        else if (lives == 2) color = NamedTextColor.YELLOW;
        else if (lives == 1) color = NamedTextColor.RED;
        else color = NamedTextColor.DARK_RED;

        // Format: name [3] — same as NPCs
        Component prefix = Component.empty();
        Component suffix = Component.text(" [", NamedTextColor.DARK_GRAY)
            .decoration(TextDecoration.ITALIC, false)
            .append(Component.text(String.valueOf(lives), color)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false))
            .append(Component.text("]", NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Scoreboard board = viewer.getScoreboard();
            if (board == null) board = Bukkit.getScoreboardManager().getMainScoreboard();

            String teamName = "lv_" + player.getName();
            if (teamName.length() > 16) teamName = teamName.substring(0, 16);

            Team team = board.getTeam(teamName);
            if (team == null) team = board.registerNewTeam(teamName);

            team.prefix(prefix);
            team.suffix(suffix);
            team.addPlayer(player);
        }
    }

    public static void removeNametag(Player player) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            Scoreboard board = viewer.getScoreboard();
            if (board == null) continue;
            String teamName = "lv_" + player.getName();
            if (teamName.length() > 16) teamName = teamName.substring(0, 16);
            Team team = board.getTeam(teamName);
            if (team != null) team.unregister();
        }
    }
}
