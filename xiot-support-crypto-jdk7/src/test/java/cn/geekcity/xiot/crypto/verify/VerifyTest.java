package cn.geekcity.xiot.crypto.verify;

import cn.geekcity.xiot.crypto.ed25519.Ed25519Keypair;
import org.junit.Test;

import java.util.Map;

public class VerifyTest {

    @Test
    public void test() throws Exception {

        Server server = new Server();
        Device device = new Device(server.deviceKeyPair(), server.serverKeyPair());

        try {
            Map<String, Object> start = device.startVerify();
            Map<String, Object> answerStart = server.answerStart(start);
            Map<String, Object> finish = device.finishVerify(answerStart);
            Map<String, Object> answerFinish = server.answerFinish(finish);
            device.getFinishAnswer(answerFinish);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    @Test
    public void test1() {
        System.out.println("-------------------------");
        for (int i = 0; i < 10; i++) {
            String seed = String.valueOf(Math.random());
            byte[] bytes = seed.getBytes();
            Ed25519Keypair keypair = new Ed25519Keypair(bytes);
            System.out.println("seed string:      " + seed);
            System.out.println("seedBytes string: " + bytes.length);
            System.out.println("pk:               " + keypair.getPublicKey().getAbyte().length);
            System.out.println("sk:               " + keypair.getPrivateKey().geta().length);
            System.out.println("-------------------------");
        }
    }
}
