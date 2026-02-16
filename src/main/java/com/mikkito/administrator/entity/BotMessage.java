package com.mikkito.administrator.entity;


@Entity
@Table(name = "bot_message")
public class BotMessage {
	
	@Id
	@GeneratedValue
	private UUID id;
	
	private Long tgChatId;
	
	@ManyToOne(fetch = FetchType.LAZY)
	private User user;
	
	@Enumerated(EnumType.STRING)
	private MessageDirection direction;
	
	@Lob
	private String text;
	
	private OffsetDateTime sentAt;
}
