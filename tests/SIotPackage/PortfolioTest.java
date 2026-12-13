package SIotPackage;
import javax.swing.*;
import java.util.concurrent.*;
public class PortfolioTest {
    static void check(boolean ok,String msg){if(!ok) throw new AssertionError(msg);}
    public static void main(String[] args) throws Exception {
        var result=ScenarioComparison.run("data/synthetic.csv",1,2,0,8);
        check(result.baseline().size()==4,"baseline count: "+result.baseline().size());
        check(result.intervention().size()==3,"intervention count: "+result.intervention().size());
        check(ScenarioComparison.run("data/synthetic.csv",1,2,0,0).intervention().isEmpty(),"immediate isolation");
        check(ScenarioComparison.run("data/synthetic.csv",1,2,0,100).baseline().size()==ScenarioComparison.run("data/synthetic.csv",1,2,0,100).intervention().size(),"late isolation");
        final PortfolioApp[] app=new PortfolioApp[1]; CountDownLatch heartbeat=new CountDownLatch(1);
        SwingUtilities.invokeAndWait(()->{app[0]=new PortfolioApp();app[0].run.doClick();check(!app[0].run.isEnabled(),"running guard");SwingUtilities.invokeLater(heartbeat::countDown);});
        check(heartbeat.await(2,TimeUnit.SECONDS),"event thread responsive");
        long end=System.nanoTime()+TimeUnit.SECONDS.toNanos(10);
        while(System.nanoTime()<end){final boolean[] done={false};SwingUtilities.invokeAndWait(()->{if(app[0].run.isEnabled()){check(app[0].baselineCount.getText().startsWith("4"),"UI baseline");check(app[0].interventionCount.getText().startsWith("3"),"UI isolation");done[0]=true;}});if(done[0]){System.out.println("PASS: scenario counts, immediate/late isolation and asynchronous Swing result");return;}Thread.sleep(20);}
        throw new AssertionError("UI timeout");
    }
}
