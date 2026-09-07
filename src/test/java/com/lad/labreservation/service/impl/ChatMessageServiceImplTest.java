package com.lad.labreservation.service.impl;

import com.lad.labreservation.entity.ChatMessage;
import com.lad.labreservation.mapper.ChatMessageMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatMessageServiceImplTest {

    @Mock
    private ChatMessageMapper chatMessageMapper;

    @InjectMocks
    private ChatMessageServiceImpl chatMessageService;

    @Test
    void sendRejectsBlankContent() {
        assertThrows(RuntimeException.class, () -> chatMessageService.send(1, 2, "  "));
    }

    @Test
    void sendStoresTrimmedMessage() {
        when(chatMessageMapper.insert(any(ChatMessage.class))).thenReturn(1);

        ChatMessage result = chatMessageService.send(1, 2, "  hello  ");

        ArgumentCaptor<ChatMessage> captor = ArgumentCaptor.forClass(ChatMessage.class);
        verify(chatMessageMapper).insert(captor.capture());
        assertEquals("hello", captor.getValue().getContent());
        assertEquals(1, result.getSenderId());
        assertEquals(2, result.getReceiverId());
    }
}