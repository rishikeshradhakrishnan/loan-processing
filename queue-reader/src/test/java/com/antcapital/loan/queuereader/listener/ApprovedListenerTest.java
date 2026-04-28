package com.antcapital.loan.queuereader.listener;

import com.antcapital.loan.queuereader.handler.ApprovalHandler;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class ApprovedListenerTest {

    @Test
    void delegatesToHandler() {
        ApprovalHandler handler = mock(ApprovalHandler.class);
        ApprovedListener listener = new ApprovedListener(handler);

        listener.onMessage("uuid-x");

        verify(handler).accept("uuid-x");
        verifyNoMoreInteractions(handler);
    }
}
