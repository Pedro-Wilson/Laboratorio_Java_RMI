package br.ufc.qxd.protocol;

import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;
    public int messageType; // 0 = Request, 1 = Reply (for symmetry)
    public int requestId;
    public String objectReference;
    public String methodId;
    public String arguments; // JSON encoded arguments

    public Request() {}

    public Request(int messageType, int requestId, String objectReference, String methodId, String arguments) {
        this.messageType = messageType;
        this.requestId = requestId;
        this.objectReference = objectReference;
        this.methodId = methodId;
        this.arguments = arguments;
    }
}
