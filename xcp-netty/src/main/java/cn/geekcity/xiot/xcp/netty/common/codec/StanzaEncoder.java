package cn.geekcity.xiot.xcp.netty.common.codec;

import cn.geekcity.xiot.xcp.stanza.codec.generic.impl.StanzaCodec;
import cn.geekcity.xiot.xcp.stanza.iq.IQ;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import org.json.JSONObject;

import java.util.List;

/**
 * @author ouyang
 */
@ChannelHandler.Sharable
public class StanzaEncoder extends MessageToMessageEncoder<IQ> {

    private static StanzaEncoder INSTANCE;
    private static final Object OBJECT = new Object();
    private final StanzaCodec codec;

    /**
     * StanzaEncoder instance getter
     * @param codec codec
     * @return StanzaEncoder
     */
    public static StanzaEncoder getInstance(StanzaCodec codec) {
        synchronized (OBJECT) {
            if (INSTANCE == null) {
                INSTANCE = new StanzaEncoder(codec);
            }

            return INSTANCE;
        }
    }

    private StanzaEncoder(StanzaCodec codec) {
        this.codec = codec;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, IQ msg, List<Object> out) throws Exception {
        out.add(doEncode(ctx.alloc(), msg));
    }

    private ByteBuf doEncode(ByteBufAllocator allocator, IQ message) {
        JSONObject object = codec.encode(message);

        System.out.println("send: " + object.toString());

        byte[] bytes = object.toString().getBytes();
        ByteBuf buf = allocator.buffer(bytes.length);
        buf.writeBytes(bytes);
        return buf;
    }
}