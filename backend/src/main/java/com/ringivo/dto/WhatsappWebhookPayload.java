package com.ringivo.dto;

import java.util.List;

public record WhatsappWebhookPayload(
    String object,
    List<Entry> entry
) {
    public record Entry(
        String id,
        List<Change> changes
    ) {}

    public record Change(
        Value value,
        String field
    ) {}

    public record Value(
        String messaging_product,
        Metadata metadata,
        List<Contact> contacts,
        List<Message> messages
    ) {}

    public record Metadata(
        String display_phone_number,
        String phone_number_id
    ) {}

    public record Contact(
        Profile profile,
        String wa_id
    ) {}

    public record Profile(
        String name
    ) {}

    public record Message(
        String from,
        String id,
        String timestamp,
        Text text,
        String type,
        Interactive interactive,
        Button button
    ) {}

    public record Interactive(
        String type,
        ButtonReply button_reply,
        ListReply list_reply
    ) {}

    public record ButtonReply(
        String id,
        String title
    ) {}

    public record ListReply(
        String id,
        String title
    ) {}

    public record Button(
        String text,
        String payload
    ) {}

    public record Text(
        String body
    ) {}
}
