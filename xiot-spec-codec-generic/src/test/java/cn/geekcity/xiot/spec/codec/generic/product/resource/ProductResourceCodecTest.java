package cn.geekcity.xiot.spec.codec.generic.product.resource;


import cn.geekcity.xiot.spec.product.resource.ProductResource;
import org.json.JSONObject;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.util.Iterator;

import static org.junit.Assert.fail;

public class ProductResourceCodecTest {

    @Test
    public void test() throws URISyntaxException, IOException {
        decodeRequest("/product/resource");
    }

    private void decodeRequest(String resource) throws URISyntaxException, IOException {
        String homePath = System.getProperty("user.dir");
        homePath = homePath.substring(0, homePath.lastIndexOf(File.separator)) + "/resources/spec" + resource;
        File folder = new File(homePath);
        if (folder.isFile()) {
            throw new IOException("resource is not folder: " + resource);
        }

        File[] files = folder.listFiles();
        if (files == null) {
            throw new IOException("folder not contains files: " + resource);
        }

        for (File file : files) {
            this.decode(file);
        }
    }

    private void decode(File file) throws IOException {
        System.out.println("check: " + file.getAbsolutePath());

        if (file.isDirectory()) {
            return;
        }

        JSONObject object = new JSONObject(new String(Files.readAllBytes(file.toPath())));
        decode(object);
    }

    private void decode(JSONObject object) {
        ProductResource s = ProductResourceCodec.decode(object);
        JSONObject newObject = ProductResourceCodec.encode(s);
        if (! object.equals(newObject)) {
            String s1 = object.toString();
            String s2 = newObject.toString();

            if (! s1.equals(s2)) {
                System.out.println("    check failed: " );
                System.out.println("    old => " + s1);
                System.out.println("    new => " + s2);
//                fail();
            }
            //适用于非array的
            boolean result= false;
            Iterator<String> keys= object.keySet().iterator();
            while(keys.hasNext()){
                String x= keys.next();
                if(object.get(x) instanceof JSONObject){
                    JSONObject j1= (JSONObject) object.get(x);
                    JSONObject j2= (JSONObject) newObject.get(x);
                    Iterator<String> key2s= j1.keySet().iterator();
                    while(key2s.hasNext()){
                        String y= key2s.next();
                        result=!(j1.get(y)+"").equals(j2.get(y)+"");
                        if(result) break;
                    }
                }else if(object.get(x) instanceof String){
                    result= !object.get(x).equals(newObject.get(x));
                }
                if(result) break;
            }
            if(result){
                fail();
            }
        }
    }
}