package de.hitohitonika.myjavabot.discord.handler;

import io.quarkus.logging.Log;
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;

@ApplicationScoped
@Startup
public class UserSpamHandler extends ListenerAdapter {
    private final int DEFAULT_AMOUNT = 1;
    private final String DEFAULT_MESSAGE = "<@%s> will dich uwu";

    public UserSpamHandler(JDA jda) {
        jda.addEventListener(this);
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        if (event.getName().equals("spam")) {
            event.deferReply().queue();
            Log.info("Processing spam Command!");

            int amount = getAmount(event);

            User user = getUser(event);
            if (user == null) {
                return;
            }

            String message = getMessage(event);

            event.getHook().sendMessage("Taktische Nuke gegen <@%s> wird abgefeuert!".formatted(user.getId())).queue();

            if (message.equals(DEFAULT_MESSAGE)) {
                user.openPrivateChannel().queue((channel) -> {
                    for (int i = 0; i < amount; i++) {
                        channel.sendMessage(String.format(DEFAULT_MESSAGE, event.getUser().getId())).queue();
                    }
                });
            } else {
                user.openPrivateChannel().queue((channel) -> {
                    for (int i = 0; i < amount; i++) {
                        channel.sendMessage(message).queue();
                    }
                });
            }
        }
    }

    private int getAmount(SlashCommandInteractionEvent event) {
        int amount = event.getOption("amount", DEFAULT_AMOUNT, OptionMapping::getAsInt);
        return Math.clamp(amount, 1, 20);

    }

    private User getUser(SlashCommandInteractionEvent event) {
        try {
            var user = event.getOption("target").getAsUser();
            if (user.isBot() || user.isSystem()) {
                event.getHook().sendMessage("Kreativ, Discord erlaubt aber leider so faxen nicht 😭").queue();
                return null;
            }
            return user;
        } catch (Exception e) {
            Log.debug("No target was given, aborting...");
            event.getHook().sendMessage("Du Trottel hast kein Target angegeben 💀").queue();
            return null;
        }
    }

    private String getMessage(SlashCommandInteractionEvent event) {
        try {
            return event.getOption("message").getAsString();
        } catch (Exception e) {
            Log.debug("No Message was given, proceeds with Default");
            return DEFAULT_MESSAGE;
        }
    }

}
