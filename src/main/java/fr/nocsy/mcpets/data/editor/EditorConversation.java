package fr.nocsy.mcpets.data.editor;

import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EditorConversation {

    private static final Map<UUID, EditorConversation> conversations = new ConcurrentHashMap<>();

    @Getter
    private Player player;

    @Getter
    private EditorItems editorItem;

    public EditorConversation(Player p, EditorItems editorItem) {
        this.player = p;
        this.editorItem = editorItem;
    }

    public static EditorConversation getConversation(Player p) {
        return conversations.get(p.getUniqueId());
    }

    public void start() {
        conversations.put(player.getUniqueId(), this);
        player.sendMessage("§a请在聊天框中输入要为「§e" + editorItem.getDisplayLabel() + "§a」设置的值。");

        if (editorItem.getType().equals(EditorExpectationType.STRING_LIST)) {
            player.sendMessage("§e多个元素请用英文逗号 §c, §e分隔，例如：§6SPELL,SHIELD");
        }
        player.sendMessage("§a输入 §c退出§a（或 §cQuit§a）可取消本次修改。");
    }

    public boolean entryMatch(String entry) {
        return editorItem.getType().matches(entry);
    }

    public Object output(String entry) {
        return editorItem.getType().parse(entry);
    }

    public void quit() {
        conversations.remove(player.getUniqueId());
        player.sendMessage("§c已取消修改，当前值保持不变。");
    }

    public void end() {
        conversations.remove(player.getUniqueId());
        player.sendMessage("§a已成功修改「§e" + editorItem.getDisplayLabel() + "§a」的值！");
        player.sendMessage("§a请记得执行 §n/mcpets reload§a 重载插件使更改生效。");
    }

    /**
     * Clear all active editor conversations.
     * Called on plugin disable to prevent {@link IllegalStateException} (zip file closed)
     * that occurs when a listener tries to load a class from an already unloaded JAR.
     */
    public static void clearAll() {
        for (EditorConversation conversation : conversations.values()) {
            if (conversation.getPlayer() != null && conversation.getPlayer().isOnline()) {
                conversation.getPlayer().sendMessage("§c插件已重载，当前编辑器会话已中断。");
            }
        }
        conversations.clear();
    }
}
