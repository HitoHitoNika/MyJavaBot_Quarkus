package de.hitohitonika.myjavabot.discord.detectors;

import io.quarkus.logging.Log;
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
@Startup
public class TwitterLinkDetector extends ListenerAdapter {

    private final List<String> twitterLinks;
    private final Pattern twitterPattern = Pattern.compile("https://(twitter|x)\\.com/", Pattern.CASE_INSENSITIVE);

    public TwitterLinkDetector(
            JDA jda,
            @ConfigProperty(name = "discord.twitter.betterEmbeds") List<String> twitterLinks
    ) {
        this.twitterLinks = twitterLinks;
        jda.addEventListener(this);
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent messageReceivedEvent) {
        String content = messageReceivedEvent.getMessage().getContentRaw();
        var matcher = twitterPattern.matcher(content);

        if (messageReceivedEvent.getAuthor().isBot() || !matcher.find())
            return;

        Log.info("Received a twitter link: " + content.toLowerCase());

        messageReceivedEvent.getChannel().sendTyping().queue();

        String result = "<@%s>".formatted(messageReceivedEvent.getAuthor().getId()) + ": ";

        var index = ThreadLocalRandom.current().nextInt(twitterLinks.size());
        String replacement = twitterLinks.get(index);

        content = matcher.replaceAll(Matcher.quoteReplacement(replacement));


        result += content;

        if (messageReceivedEvent.getChannelType() != ChannelType.PRIVATE) {
            messageReceivedEvent.getMessage().delete().queue();
        }
        messageReceivedEvent.getChannel().sendMessage(result).queue();

    }
}
