import java.lang.reflect.*;
import java.util.*;

public class HidTest {
    static Class<?> iface;
    static Object svc;

    public static void main(String[] a) {
        try {
            run(a);
        } catch (Throwable t) {
            System.out.println("EXC: " + t);
            t.printStackTrace(System.out);
        }
    }

    static Object m(String name, Class<?>[] p, Object... args) throws Exception {
        Method mm = iface.getMethod(name, p);
        mm.setAccessible(true);
        return mm.invoke(svc, args);
    }

    static void run(String[] a) throws Exception {
        iface = Class.forName("vendor.bytedance.hardware.factorytest.V1_0.IFactoryTest");
        for (Method mm : iface.getDeclaredMethods()) {
            if (mm.getName().equals("getService") && mm.getParameterCount() == 1
                    && mm.getParameterTypes()[0] == String.class) {
                mm.setAccessible(true);
                svc = mm.invoke(null, "default");
                break;
            }
        }
        if (svc == null) {
            for (Method mm : iface.getDeclaredMethods()) {
                if (mm.getName().equals("getService") && mm.getParameterCount() == 0) {
                    mm.setAccessible(true);
                    svc = mm.invoke(null);
                    break;
                }
            }
        }
        System.out.println("SVC=" + svc + " class=" + (svc == null ? "null" : svc.getClass().getName()));
        if (svc == null) return;
        String op = a.length > 0 ? a[0] : "info";
        if (op.equals("info")) {
            System.out.println("desc=" + m("interfaceDescriptor", new Class<?>[0]));
            System.out.println("version=" + m("ft_get_dev_version", new Class<?>[0]));
            System.out.println("sn=" + m("ft_get_sn", new Class<?>[0]));
            System.out.println("bsn=" + m("ft_get_bsn", new Class<?>[0]));
            System.out.println("ddr=" + m("ft_get_dev_ddr", new Class<?>[0]));
            System.out.println("emmc=" + m("ft_get_dev_emmc", new Class<?>[0]));
        } else if (op.equals("read")) {
            System.out.println("READ=" + m("readSysFile", new Class<?>[]{String.class}, a[1]));
        } else if (op.equals("write")) {
            System.out.println("WRITE=" + m("writeSysFile", new Class<?>[]{String.class, String.class}, a[1], a[2]));
        } else if (op.equals("prop")) {
            System.out.println("PROP=" + m("setProperty", new Class<?>[]{String.class, String.class}, a[1], a[2]));
        } else if (op.equals("cmd")) {
            System.out.println("CMD=" + m("requestCmdTest", new Class<?>[]{String.class, String.class}, a[1], a.length > 2 ? a[2] : ""));
        } else if (op.equals("flag")) {
            System.out.println("FLAG00=" + m("ft_get_factory_test_flag", new Class<?>[]{int.class, int.class}, 0, 0));
            System.out.println("FLAG01=" + m("ft_get_factory_test_flag", new Class<?>[]{int.class, int.class}, 0, 1));
        } else if (op.equals("setflag")) {
            System.out.println("SETFLAG=" + m("ft_set_factory_test_flag", new Class<?>[]{int.class, int.class, String.class},
                    Integer.parseInt(a[1]), Integer.parseInt(a[2]), a.length > 3 ? a[3] : ""));
        } else if (op.equals("clearflag")) {
            System.out.println("CLEARFLAG=" + m("ft_clear_factory_test_flag", new Class<?>[]{int.class, int.class},
                    Integer.parseInt(a[1]), Integer.parseInt(a[2])));
        } else if (op.equals("override")) {
            System.out.println("OVERRIDE=" + m("overrideFile", new Class<?>[]{String.class, String.class}, a[1], a[2]));
        } else if (op.equals("remove")) {
            System.out.println("REMOVE=" + m("removeFile", new Class<?>[]{String.class}, a[1]));
        } else if (op.equals("readzone")) {
            System.out.println("READZONE=" + m("readFactoryZone", new Class<?>[]{int.class, int.class},
                    Integer.parseInt(a[1]), Integer.parseInt(a[2])));
        } else if (op.equals("writezone")) {
            System.out.println("WRITEZONE=" + m("writeFactoryZone", new Class<?>[]{String.class, int.class, int.class},
                    a[1], Integer.parseInt(a[2]), Integer.parseInt(a[3])));
        } else {
            System.out.println("unknown op " + op);
        }
    }
}
