package org.wcfc.learning.resources;

import java.util.List;
import org.apache.commons.text.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.palantir.roboslack.api.MessageRequest;
import com.palantir.roboslack.api.attachments.Attachment;
import com.palantir.roboslack.api.attachments.Attachment.Builder;
import com.palantir.roboslack.api.attachments.components.Color;
import com.palantir.roboslack.api.markdown.SlackMarkdown;
import com.palantir.roboslack.webhook.api.model.WebHookToken;
import com.palantir.roboslack.webhook.api.model.response.ResponseCode;
import com.palantir.roboslack.webhook.SlackWebHookService;

import org.wcfc.learning.LearningConfiguration;

import name.fraser.neil.plaintext.diff_match_patch.Diff;

public class Slack {
	private static final Logger LOG = LoggerFactory.getLogger(Slack.class);
	
	private static Slack instance = null;

	// WCFC #quiz channel : T0H7FTUQK/BK30U0GN6/EFA1l3LQQQmwURQ9zb6AxXsn
	// Planez.co #notification channel : TAYTPJJF5/BJWDQSDU5/ozUZXKy2x3TvuSixP2AfL5cf
	WebHookToken token;

	private LearningConfiguration config;
	
	public Slack(LearningConfiguration config) {
		token = WebHookToken.fromString(config.getSlackTarget());
		Slack.instance = this;
		this.config = config;
	}
	
	public static Slack instance() {
		return Slack.instance;
	}
	
	public void sendMessage(String msg) {
		if (msg != null) {
			LOG.info("Sending : LEARN : {}", msg);
			if (config.getMode().equals("PROD") ) {
				MessageRequest message = MessageRequest.builder()
		                .username("roboslack")
		                // SlackMarkdown string decoration is handled automatically in fields that require it,
		                // so this is valid:
		                .iconEmoji(SlackMarkdown.EMOJI.decorate("smile"))
		                .text("LEARN : " + msg)
		                .build();
				ResponseCode response = SlackWebHookService.with(token)
	                    .sendMessage(message);
				if (response.name().equals("ok")) {
					LOG.error("Failed to send slack message : {}", response);
				}
			}
		}
	}
	
	public void sendDiffs(String msg, List<Diff> diffs) {
		MessageRequest.Builder message = MessageRequest.builder().username("roboslack").iconEmoji("smile").text(msg);
		Builder attachment = Attachment.builder();
		if (diffs.size() > 0) {
			for (Diff diff : diffs) {
				if (diff.operation.name().equals("EQUAL")) {
					attachment.color(Color.of("#b2b2b8"));
				} else if (diff.operation.name().equals("INSERT")) {
					attachment.color(Color.of("#3fd970"));
				} else if (diff.operation.name().equals("DELETE")) {
					attachment.color(Color.of("#d9473f"));
				} else {
					attachment.color(Color.of("#111112"));
				}
				String output = StringEscapeUtils.escapeJava(diff.text);
				message.addAttachments(attachment.fallback(output).text(output).build());
			}
		}
		ResponseCode response = SlackWebHookService.with(token).sendMessage(message.build());
		if (response.name().equals("ok")) {
			LOG.error("Failed to send slack message : {}", response);
		}
	}
}
