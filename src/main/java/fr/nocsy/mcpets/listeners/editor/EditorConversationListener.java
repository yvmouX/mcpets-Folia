package fr.nocsy.mcpets.listeners.editor;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.ItemsListConfig;
import fr.nocsy.mcpets.data.editor.*;
import fr.nocsy.mcpets.data.livingpets.PetFoodType;
import fr.nocsy.mcpets.utils.FoliaScheduler;
import fr.nocsy.mcpets.utils.PetAnnouncement;
import fr.nocsy.mcpets.utils.PetMath;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.Arrays;
import java.util.UUID;

public class EditorConversationListener implements Listener {

    public void syncOpenEditor(Player p, EditorState newState) {
        final UUID uuid = p.getUniqueId();
        FoliaScheduler.runEntity(p, () -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || !player.isOnline())
                return;
            Editor editor = Editor.getEditor(player);
            if (newState != null)
                editor.setState(newState);
            editor.openEditor();
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void listen_conversation(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        EditorConversation conversation = EditorConversation.getConversation(p);

        if (conversation == null)
            return;

        e.setCancelled(true);

        String entry = e.getMessage();

        // If they wanna abandon the process
        if (entry.equalsIgnoreCase("quit") || entry.equals("退出")) {
            conversation.quit();
            syncOpenEditor(p, null);
            return;
        }

        // If the output type isn't respected, ask for another one.
        if (!conversation.entryMatch(entry)) {
            if (conversation.getEditorItem().getType().equals(EditorExpectationType.MYTHICMOB)) {
                p.sendMessage("§cMythicMob §e" + entry + "§c 不存在，请检查 MythicMobs 怪物配置中的 ID。");
            }
            else if (conversation.getEditorItem().getType().equals(EditorExpectationType.SKILL)) {
                p.sendMessage("§c技能 §e" + entry + "§c 不存在，请检查 MythicMobs 技能配置中的 ID。");
            }
            else if (conversation.getEditorItem().getType().equals(EditorExpectationType.PET_CREATE)) {
                p.sendMessage("§c宠物 §e" + entry + "§c 已存在，请更换其他 ID。");
            }
            else {
                p.sendMessage("§c该参数要求的类型为：§6" + conversation.getEditorItem().getType().getName());
                p.sendMessage("§c请按正确格式重新输入。");
                if (conversation.getEditorItem().getType().equals(EditorExpectationType.ITEM_ID_OR_MATERIAL)) {
                    p.sendMessage("§b可用的物品 ID 列表：");
                    p.sendMessage("§7" + ItemsListConfig.getInstance().getItems().keySet());
                }
                else if (conversation.getEditorItem().getType().equals(EditorExpectationType.PET_ID) ||
                        conversation.getEditorItem().getType().equals(EditorExpectationType.PETFOOD_PET_LIST_ADD) ||
                        conversation.getEditorItem().getType().equals(EditorExpectationType.PETFOOD_PET_LIST_REMOVE) ||
                        conversation.getEditorItem().getType().equals(EditorExpectationType.CATEGORY_PET_LIST_ADD) ||
                        conversation.getEditorItem().getType().equals(EditorExpectationType.CATEGORY_PET_LIST_REMOVE)) {
                    p.sendMessage("§b可用的宠物 ID 列表：");
                    p.sendMessage("§7" + Pet.getObjectPets().stream().map(Pet::getId).toList());
                }
                else if (conversation.getEditorItem().getType().equals(EditorExpectationType.OPERATOR_TYPE) ) {
                    p.sendMessage("§b可用的运算符类型：");
                    p.sendMessage("§7" + Arrays.toString(PetMath.values()));
                }
                else if (conversation.getEditorItem().getType().equals(EditorExpectationType.MOUNT_TYPE) ) {
                    p.sendMessage("§b可用的骑乘类型：");
                    p.sendMessage("§7[walking, flying]");
                }
                else if (conversation.getEditorItem().getType().equals(EditorExpectationType.ANNOUNCEMENT_TYPE)) {
                    p.sendMessage("§b可用的公告类型：");
                    p.sendMessage("§7" + Arrays.toString(PetAnnouncement.values()));
                }
                else if (conversation.getEditorItem().getType().equals(EditorExpectationType.PETFOOD_TYPE)) {
                    p.sendMessage("§b可用的宠物食物类型：");
                    p.sendMessage("§7" + Arrays.toString(PetFoodType.values()));
                }
            }
            return;
        }

        // This time we have the right value, let's parse it
        final Object value = conversation.output(entry);
        final EditorItems editorItem = conversation.getEditorItem();

        FoliaScheduler.runEntity(p, () -> {
            if (!p.isOnline()) return;

            editorItem.setValue(value);
            editorItem.save(p);
            conversation.end();

            if (editorItem.getType().equals(EditorExpectationType.PET_CREATE)) {
                Pet pet = Pet.getFromId(value.toString());
                if (pet == null)
                    return;
                EditorEditing editing = EditorEditing.get(p);
                editing.setPetId(pet.getId());
                syncOpenEditor(p, EditorState.PET_EDITOR_EDIT);
                return;
            }

            syncOpenEditor(p, null);
        });
    }
}
