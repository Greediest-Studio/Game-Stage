package com.smd.gctstages.commands;

import com.smd.gctstages.StageRegistry;
import com.smd.gctstages.Stages;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.server.command.CommandTreeBase;

public class CommandStageTree extends CommandTreeBase {
    public CommandStageTree() {
        for (Action action : Action.values()) {
            addSubcommand(new Subcommand(action));
        }
    }

    private enum Action {
        ADD("add", 2),
        SILENT_ADD("silentadd", 2),
        REMOVE("remove", 2),
        SILENT_REMOVE("silentremove", 2),
        INFO("info", 1),
        CHECK("check", 2),
        CLEAR("clear", 1),
        LIST("list", 0),
        GIVE_ALL("giveAll", 0),
        REMOVE_ALL("removeAll", 0);

        final String name;
        final int arguments;

        Action(String name, int arguments) {
            this.name = name;
            this.arguments = arguments;
        }
    }

    private static final class Subcommand extends CommandBase {
        private final Action action;

        Subcommand(Action action) {
            this.action = action;
        }

        @Override
        public String getName() {
            return action.name;
        }

        @Override
        public int getRequiredPermissionLevel() {
            return action == Action.INFO ? 0 : 2;
        }

        @Override
        public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
            return action == Action.INFO || super.checkPermission(server, sender);
        }

        @Override
        public String getUsage(ICommandSender sender) {
            String usage = "/gamestage " + getName();
            if (action == Action.INFO) return usage + " [player]";
            if (action.arguments == 0) return usage;
            return usage + (action.arguments == 1 ? " <player>" : " <player> <stage>");
        }

        @Override
        public boolean isUsernameIndex(String[] args, int index) {
            return index == 0 && action.arguments > 0 && action != Action.INFO && action != Action.CHECK;
        }

        @Override
        public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
            if (action == Action.INFO) {
                EntityPlayer target = args.length == 1 ? getPlayer(server, sender, args[0])
                        : sender instanceof EntityPlayer ? (EntityPlayer) sender : null;
                showInfo(sender, target);
                return;
            }
            if (args.length != action.arguments) throw new WrongUsageException(getUsage(sender));

            switch (action) {
                case CHECK:
                    EntityPlayer player = getPlayer(server, sender, args[0]);
                    if (!Stages.has(player, args[1])) {
                        throw new CommandException("commands.gamestage.check.failure", player.getDisplayName(), args[1]);
                    }
                    notifyCommandListener(sender, this, "commands.gamestage.check.success", player.getDisplayName(), args[1]);
                    break;
                case LIST:
                    sender.sendMessage(new TextComponentTranslation("commands.gamestage.list.success",
                            StageRegistry.getStages().toString()));
                    break;
                case GIVE_ALL:
                case REMOVE_ALL:
                    Set<String> stages = StageRegistry.getStages();
                    Stages.update(getCommandSenderAsPlayer(sender), stages, action == Action.GIVE_ALL);
                    sender.sendMessage(new TextComponentTranslation("commands.gamestage." + getName() + ".success",
                            Integer.toString(stages.size()), sender.getName()));
                    break;
                case ADD:
                case SILENT_ADD:
                case REMOVE:
                case SILENT_REMOVE:
                case CLEAR:
                    for (EntityPlayerMP target : getPlayers(server, sender, args[0])) {
                        change(sender, target, args);
                    }
                    break;
            }
        }

        private void change(ICommandSender sender, EntityPlayerMP target, String[] args) {
            Object value;
            if (action == Action.CLEAR) {
                value = Stages.clear(target);
            } else {
                if (action == Action.ADD || action == Action.SILENT_ADD) {
                    Stages.add(target, args[1]);
                    if (!Stages.has(target, args[1])) return;
                } else {
                    Stages.remove(target, args[1]);
                    if (Stages.has(target, args[1])) return;
                }
                if (action == Action.SILENT_ADD || action == Action.SILENT_REMOVE) return;
                value = args[1];
            }
            String key = "commands.gamestage." + getName();
            target.sendMessage(new TextComponentTranslation(key + ".target", value));
            if (target != sender) {
                sender.sendMessage(new TextComponentTranslation(key + ".sender", value, target.getDisplayNameString()));
            }
        }

        private static void showInfo(ICommandSender sender, EntityPlayer target) {
            if (target == null) {
                sender.sendMessage(new TextComponentTranslation("commands.gamestage.info.noplayer"));
                return;
            }
            String stages = String.join(", ", Stages.get(target));
            sender.sendMessage(stages.isEmpty() ? new TextComponentTranslation("commands.gamestage.info.empty")
                    : new TextComponentString(stages));
        }
    }

    @Override
    public int getRequiredPermissionLevel () {

        return 0;
    }

    @Override
    public boolean checkPermission (MinecraftServer server, ICommandSender sender) {

        return this.getRequiredPermissionLevel() <= 0 || super.checkPermission(server, sender);
    }

    @Override
    public void execute (MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {

        if (args.length == 0) {
            sender.sendMessage(new TextComponentString(this.getSubCommands().stream().map(command -> command.getUsage(sender)).collect(Collectors.joining("\n"))));
        }
        else {
            super.execute(server, sender, args);
        }
    }

    @Override
    public String getName () {

        return "gamestage";
    }

    @Override
    public String getUsage (ICommandSender sender) {

        return "/gamestage";
    }
}
