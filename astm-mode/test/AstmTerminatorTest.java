import com.mirth.connect.plugins.astmmode.*;
import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets;
public class AstmTerminatorTest {
  static String frame(int fn, String text, char end, String term, boolean cs) {
    byte[] body=(fn+text+end).getBytes(StandardCharsets.ISO_8859_1);
    String c = cs ? AstmChecksumAlgorithm.ADD_MOD_256.compute(body,0,body.length) : "";
    return "\u0002"+fn+text+end+c+term;
  }
  static void run(String name, String term, boolean useChecksumCfg, boolean devSendsChecksum, boolean twoFrames) throws Exception {
    AstmProtocolProperties p = new AstmProtocolProperties(); p.setUseChecksum(useChecksumCfg); p.setFrameTimeoutMs(3000);
    try (ServerSocket ss = new ServerSocket(0)) {
      Thread dev = new Thread(() -> { try (Socket s = new Socket("127.0.0.1", ss.getLocalPort())) {
          s.setSoTimeout(3000);
          OutputStream o=s.getOutputStream(); InputStream i=s.getInputStream();
          o.write(5); o.flush(); i.read();
          String[] fr = twoFrames ? new String[]{frame(1,"H|\\^&|||Analyzer\rP|1",(char)23,term,devSendsChecksum), frame(2,"\rL|1|N\r",(char)3,term,devSendsChecksum)}
                                  : new String[]{frame(1,"H|\\^&|||Analyzer\rL|1|N\r",(char)3,term,devSendsChecksum)};
          for (String f: fr){ o.write(f.getBytes(StandardCharsets.ISO_8859_1)); o.flush(); int a=i.read(); if(a!=6){System.out.println("  dev got "+a);} }
          o.write(4); o.flush(); Thread.sleep(100);
        } catch(Exception e){ } });
      dev.start();
      try (Socket s = ss.accept()) {
        s.setSoTimeout(3000);
        AstmProtocolEngine e = new AstmProtocolEngine(p, StandardCharsets.ISO_8859_1, m -> { if (m.contains("Accepted")||m.contains("stray")) System.out.println("  log: "+m);} );
        long t=System.currentTimeMillis();
        try { String msg = e.receiveMessage(new BufferedInputStream(s.getInputStream()), s.getOutputStream());
          System.out.println("OK   "+name+" ("+(System.currentTimeMillis()-t)+" ms): "+msg.replace("\r","<CR>"));
        } catch (Exception ex) { System.out.println("FAIL "+name+": "+ex.getMessage()); }
      }
      dev.join();
    }
  }
  public static void main(String[] a) throws Exception {
    run("CR LF", "\r\n", true, true, false);
    run("CR LF 2 frames ETB", "\r\n", true, true, true);
    run("LF only", "\n", true, true, true);
    run("CR only", "\r", true, true, true);
    run("LF CR", "\n\r", true, true, false);
    run("device sends checksum, Use Checksum off", "\r\n", false, true, false);
    run("device sends no checksum, Use Checksum on", "\r\n", true, false, false);
  }
}
