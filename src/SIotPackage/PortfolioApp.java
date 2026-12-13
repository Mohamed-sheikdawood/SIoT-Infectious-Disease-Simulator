package SIotPackage;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Standalone portfolio interface created with AI assistance, December 2026. */
public final class PortfolioApp extends JPanel {
    final JTextField file = new JTextField("data/synthetic.csv", 25);
    final JSpinner root = new JSpinner(new SpinnerNumberModel(1, 0, Integer.MAX_VALUE, 1));
    final JSpinner duration = new JSpinner(new SpinnerNumberModel(2, 1, Integer.MAX_VALUE, 1));
    final JSpinner radius = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 1.0e10, 1.0));
    final JSpinner cutoff = new JSpinner(new SpinnerNumberModel(8, 0, Integer.MAX_VALUE, 1));
    final JButton run = new JButton("Run comparison");
    final JLabel status = new JLabel("Ready — synthetic data only");
    final JTree baseline = new JTree(new DefaultMutableTreeNode("Run to see results"));
    final JTree intervention = new JTree(new DefaultMutableTreeNode("Run to see results"));
    final JLabel baselineCount = new JLabel("—");
    final JLabel interventionCount = new JLabel("—");
    public PortfolioApp() {
        super(new BorderLayout(16,16));
        setBorder(BorderFactory.createEmptyBorder(24,24,24,24));
        JPanel header = new JPanel(new BorderLayout(0,6));
        JLabel title = new JLabel("SIoT | Contact-tracking simulator");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        header.add(title, BorderLayout.NORTH);
        header.add(new JLabel("Academic research prototype • standalone portfolio edition"), BorderLayout.SOUTH);
        JPanel fields = new JPanel(new GridLayout(0,2,10,8));
        JButton browse = new JButton("Browse CSV");
        browse.addActionListener(e -> { JFileChooser chooser = new JFileChooser(); if (chooser.showOpenDialog(this)==JFileChooser.APPROVE_OPTION) file.setText(chooser.getSelectedFile().getPath()); });
        JPanel path = new JPanel(new BorderLayout(6,0)); path.add(file); path.add(browse,BorderLayout.EAST);
        fields.add(new JLabel("Mobility dataset")); fields.add(path);
        fields.add(new JLabel("Initially infected user ID")); fields.add(root);
        fields.add(new JLabel("Minimum contact duration (seconds)")); fields.add(duration);
        fields.add(new JLabel("Radius (scaled coordinate units)")); fields.add(radius);
        fields.add(new JLabel("Root isolation cutoff (seconds)")); fields.add(cutoff);
        JPanel top = new JPanel(new BorderLayout(0,16)); top.add(header,BorderLayout.NORTH); top.add(fields); top.add(run,BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        JPanel trees = new JPanel(new GridLayout(1,2,12,0));
        trees.add(treePanel("Baseline tracking",baselineCount,baseline));
        trees.add(treePanel("Root isolation scenario",interventionCount,intervention));
        add(trees);
        JPanel footer = new JPanel(new BorderLayout(0,6)); footer.add(status,BorderLayout.NORTH);
        footer.add(new JLabel("Illustrative model only. No clinical validation or real-time device integration."),BorderLayout.SOUTH); add(footer,BorderLayout.SOUTH);
        run.addActionListener(e -> start());
    }
    static JPanel treePanel(String name,JLabel count,JTree tree) {
        JPanel p=new JPanel(new BorderLayout(0,6)); p.setBorder(BorderFactory.createTitledBorder(name));
        count.setFont(count.getFont().deriveFont(Font.BOLD,20f)); p.add(count,BorderLayout.NORTH); p.add(new JScrollPane(tree)); return p;
    }
    void start() {
        String path=file.getText(); int id=(Integer)root.getValue(), d=(Integer)duration.getValue(), q=(Integer)cutoff.getValue(); double r=(Double)radius.getValue();
        run.setEnabled(false); status.setText("Running comparison…"); baselineCount.setText("—"); interventionCount.setText("—");
        baseline.setModel(new javax.swing.tree.DefaultTreeModel(new DefaultMutableTreeNode("Running…")));
        intervention.setModel(new javax.swing.tree.DefaultTreeModel(new DefaultMutableTreeNode("Running…")));
        new SwingWorker<ScenarioComparison.Result,Void>() {
            protected ScenarioComparison.Result doInBackground() {return ScenarioComparison.run(path,id,d,r,q);}
            protected void done() {try {
                var result=get(); display(baseline,baselineCount,id,d,result.baseline()); display(intervention,interventionCount,id,d,result.intervention());
                status.setText("Complete — counts exclude initially infected user");
            } catch(Exception ex) { Throwable c=ex.getCause()==null?ex:ex.getCause(); status.setText("Error: "+c.getMessage()); }
            finally {run.setEnabled(true);} }
        }.execute();
    }
    static void display(JTree tree,JLabel count,int id,int duration,List<ContactPoint> contacts) {
        DefaultMutableTreeNode top = new DefaultMutableTreeNode("User "+id+" (initial)");
        Map<Integer,DefaultMutableTreeNode> nodes=new HashMap<>(); nodes.put(id,top);
        for(ContactPoint c: contacts) {DefaultMutableTreeNode node=new DefaultMutableTreeNode("User "+c.two.of+" • contact "+c.timeFrom+"s • threshold "+((long)c.timeFrom+duration)+"s"); nodes.get(c.one.of).add(node); nodes.put(c.two.of,node);}
        tree.setModel(new javax.swing.tree.DefaultTreeModel(top)); for(int i=0;i<tree.getRowCount();i++) tree.expandRow(i);
        count.setText(contacts.size()+" modelled new contacts");
    }
    public static void main(String[] args) {SwingUtilities.invokeLater(()-> {JFrame frame=new JFrame("SIoT Simulator — portfolio edition"); frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); frame.setContentPane(new PortfolioApp()); frame.setSize(940,700); frame.setLocationRelativeTo(null); frame.setVisible(true);});}
}
