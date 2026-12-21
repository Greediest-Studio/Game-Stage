package com.smd.gctstages.integration.ftbquests;

import com.feed_the_beast.ftblib.lib.gui.GuiIcons;
import com.feed_the_beast.ftbquests.integration.gamestages.GameStageReward;
import com.feed_the_beast.ftbquests.integration.gamestages.GameStageTask;
import com.feed_the_beast.ftbquests.quest.Quest;
import com.feed_the_beast.ftbquests.quest.QuestData;
import com.feed_the_beast.ftbquests.quest.ServerQuestFile;
import com.feed_the_beast.ftbquests.quest.reward.RewardType;
import com.feed_the_beast.ftbquests.quest.task.BooleanTaskData;
import com.feed_the_beast.ftbquests.quest.task.TaskData;
import com.feed_the_beast.ftbquests.quest.task.TaskType;
import com.smd.gctstages.Stages;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;

public final class FTBQuestsCompat {
    private static final ResourceLocation ID = new ResourceLocation("ftbquests", "gamestage");
    private static RewardType reward;
    private static TaskType task;
    // Only track stage tasks. Weak keys allow old quest files and editor previews to be collected.
    private static final Set<StageTask> tasks = Collections.newSetFromMap(new WeakHashMap<>());

    public static void register() {
        MinecraftForge.EVENT_BUS.register(FTBQuestsCompat.class);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rewards(RegistryEvent.Register<RewardType> event) {
        if (event.getRegistry().containsKey(ID)) return;
        reward = new RewardType(StageReward::new).setIcon(GuiIcons.CONTROLLER);
        reward.setRegistryName(ID);
        event.getRegistry().register(reward);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tasks(RegistryEvent.Register<TaskType> event) {
        if (event.getRegistry().containsKey(ID)) return;
        task = new TaskType(StageTask::new).setIcon(GuiIcons.CONTROLLER);
        task.setRegistryName(ID);
        event.getRegistry().register(task);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void login(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) refresh((EntityPlayerMP) event.player);
    }

    public static void refresh(EntityPlayerMP player) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        if (file == null || task == null) return;
        QuestData data = file.getData(player);
        if (data == null) return;
        ArrayList<StageTask> snapshot;
        synchronized (tasks) {
            snapshot = new ArrayList<>(tasks);
        }
        for (StageTask t : snapshot) {
            if (t.getQuestFile() == file && t.quest.tasks.contains(t)
                    && t.quest.canStartTasks(data) && Stages.has(player, t.stage)) {
                data.getTaskData(t).submitTask(player);
            }
        }
    }

    public static final class StageTask extends GameStageTask {
        public StageTask(Quest quest) {
            super(quest);
            if (quest != null && quest.getQuestFile() instanceof ServerQuestFile) {
                synchronized (tasks) {
                    tasks.add(this);
                }
            }
        }

        @Override
        public TaskType getType() { return task; }

        @Override
        public TaskData createData(QuestData data) {
            return new BooleanTaskData<StageTask>(this, data) {
                @Override
                public boolean canSubmit(EntityPlayerMP player) {
                    return Stages.has(player, StageTask.this.stage);
                }
            };
        }
    }

    public static final class StageReward extends GameStageReward {
        public StageReward(Quest quest) { super(quest); }

        @Override
        public RewardType getType() { return reward; }

        @Override
        public void claim(EntityPlayerMP player, boolean notify) {
            if (stage == null || stage.trim().isEmpty() || Stages.has(player, stage) != remove) return;
            if (remove) Stages.remove(player, stage);
            else Stages.add(player, stage);
            if (notify && Stages.has(player, stage) != remove) {
                player.sendMessage(new TextComponentTranslation(remove
                        ? "commands.gamestage.remove.target" : "commands.gamestage.add.target", stage));
            }
        }
    }
}
