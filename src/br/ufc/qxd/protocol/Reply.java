package br.ufc.qxd.protocol;

import java.io.Serializable;

public class Reply implements Serializable {
    private static final long serialVersionUID = 1L;
    public int messageType; // 1 = Reply
    public int requestId;
    public String result; // JSON encoded result

    public Reply() {}

    public Reply(int messageType, int requestId, String result) {
        this.messageType = messageType;
        this.requestId = requestId;
        this.result = result;
    }
}
