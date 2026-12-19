package org.embeddedt.modernfix.command;
//~ if >=26.1 'source.hasPermission(3)' -> 'source.permissions().hasPermission(Permissions.COMMANDS_ADMIN)' as _

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.embeddedt.modernfix.duck.IProfilingServerFunctionManager;

import static net.minecraft.commands.Commands.literal;
//? if forge {
import java.io.InputStream;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.embeddedt.modernfix.ModernFix;
import org.embeddedt.modernfix.structure.CachingStructureManager;
//?}
//? if >=26.1
//import net.minecraft.server.permissions.Permissions;

public class ModernFixCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("modernfix")
                        //? if forge {
                        .then(literal("upgradeStructures")
                        .requires(source -> source.hasPermission(3))
                        .executes(context -> {
                            ServerLevel level = context.getSource().getLevel();
                            if(level == null) {
                                context.getSource().sendFailure(Component.literal("Couldn't find server level"));
                                return 0;
                            }

                            ResourceManager manager = level.getServer().resources.resourceManager();
                            Map<ResourceLocation, Resource> structures = manager.listResources("structures", p -> p.getPath().endsWith(".nbt"));
                            int upgradedNum = 0;
                            Pattern pathPattern = Pattern.compile("^structures/(.*)\\.nbt$");
                            for(Map.Entry<ResourceLocation, Resource> entry : structures.entrySet()) {
                                upgradedNum++;
                                ResourceLocation found = entry.getKey();
                                Matcher matcher = pathPattern.matcher(found.getPath());
                                if(!matcher.matches())
                                    continue;
                                ResourceLocation structureLocation = new ResourceLocation(found.getNamespace(), matcher.group(1));
                                try(InputStream resource = entry.getValue().open()) {
                                    CachingStructureManager.readStructureTag(structureLocation, level.getServer().getFixerUpper(), resource);
                                    Component msg = Component.literal("checked " + structureLocation + " (" + upgradedNum + "/" + structures.size() + ")");
                                    context.getSource().sendSuccess(() -> msg, false);
                                } catch(Throwable e) {
                                    ModernFix.LOGGER.error("Couldn't upgrade structure " + found, e);
                                    context.getSource().sendFailure(Component.literal("error reading " + structureLocation + " (" + upgradedNum + "/" + structures.size() + ")"));
                                }
                            }

                            context.getSource().sendSuccess(() -> Component.literal("All structures upgraded"), false);

                            return 1;
                        }))
                        //?}
                .then(literal("mcfunctions").requires(source -> source.hasPermission(3))
                        .executes(context -> {
                            ServerLevel level = context.getSource().getLevel();
                            if(level == null) {
                                context.getSource().sendFailure(Component.literal("Couldn't find server level"));
                                return 0;
                            }
                            if (level.getServer().getFunctions() instanceof IProfilingServerFunctionManager profiler) {
                                context.getSource().sendSuccess(() -> Component.literal("mcfunction runtime breakdown:"), false);
                                for(String line : profiler.mfix$getProfilingResults().split("\n")) {
                                    context.getSource().sendSuccess(() -> Component.literal(line), false);
                                }

                                return 1;
                            } else {
                                context.getSource().sendFailure(Component.literal("ModernFix mcfunction profiling is not enabled on this server."));
                                return 0;
                            }
                        }))
        );
    }
}
