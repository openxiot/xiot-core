package cn.geekcity.xiot.spec.space.link;

import cn.geekcity.xiot.spec.space.Space;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class SpaceLinkTest {

    @Test
    public void test() {
        Space space = new Space("AA", "xxx", "AA", null, 0);
        List<Space> list = new ArrayList<>();
        list.add(space);

        SpaceLink link = SpaceLink.createLink(list, "AA", new SpaceLinkDebugger() {
            @Override
            public void print(String msg) {
                System.out.println(msg);
            }
        });

        Assert.assertNotEquals(null, link);
        Assert.assertEquals("AA", link.id());
        Assert.assertEquals("AA", link.rootId());
    }

    @Test
    public void test2() {
        Space space1 = new Space("A", "1", "A", null, 0);
        Space space2 = new Space("B", "2", "A", "A", 0);
        Space space3 = new Space("C", "3", "A", "B", 0);
        Space space4 = new Space("D", "4", "A", "C", 0);
        List<Space> list = new ArrayList<>();
        list.add(space1);
        list.add(space2);
        list.add(space3);
        list.add(space4);

        SpaceLink link = SpaceLink.createLink(list, "D", new SpaceLinkDebugger() {
            @Override
            public void print(String msg) {
                System.out.println(msg);
            }
        });

        Assert.assertNotEquals(null, link);
        Assert.assertEquals("A", link.id());
        Assert.assertEquals(4, link.depth());
    }
}
