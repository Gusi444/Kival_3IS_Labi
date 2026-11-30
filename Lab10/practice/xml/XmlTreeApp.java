package practice.xml;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayDeque;
import javax.swing.*;
import javax.swing.tree.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;
public class XmlTreeApp {
    /** SAX строит дерево по событиям; DOM-документ в памяти не создаётся. */
    public static DefaultMutableTreeNode read(Path path) throws Exception {
        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var reader = factory.newSAXParser().getXMLReader();
        reader.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, ""); reader.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        final class TreeHandler extends DefaultHandler {
            private final ArrayDeque<DefaultMutableTreeNode> stack = new ArrayDeque<>();
            private final StringBuilder text = new StringBuilder();
            private DefaultMutableTreeNode root;
            private void flush() {
                if (!stack.isEmpty() && !text.toString().isBlank()) stack.peek().add(new DefaultMutableTreeNode(text.toString().trim()));
                text.setLength(0);
            }
            @Override public void startElement(String uri, String local, String name, Attributes attributes) throws SAXException {
                if (attributes.getLength() > 0) throw new SAXException("Ожидаются теги без атрибутов");
                flush(); var element = new DefaultMutableTreeNode(name);
                if (stack.isEmpty()) root = element; else stack.peek().add(element);
                stack.push(element);
            }
            @Override public void characters(char[] buffer, int start, int count) { text.append(buffer, start, count); }
            @Override public void endElement(String uri, String local, String name) { flush(); stack.pop(); }
            @Override public void error(SAXParseException ex) throws SAXException { throw ex; }
            @Override public void fatalError(SAXParseException ex) throws SAXException { throw ex; }
        }
        TreeHandler handler = new TreeHandler(); reader.setContentHandler(handler); reader.setErrorHandler(handler);
        reader.parse(path.toUri().toString()); return handler.root;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Структура XML"); window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            JTree tree = new JTree(new DefaultMutableTreeNode("Файл не выбран"));
            JButton choose = new JButton("Выбрать файл…"); JLabel status = new JLabel("XML без атрибутов");
            choose.addActionListener(e -> {
                JFileChooser dialog = new JFileChooser();
                if (dialog.showOpenDialog(window) != JFileChooser.APPROVE_OPTION) return;
                Path file = dialog.getSelectedFile().toPath(); choose.setEnabled(false); status.setText("Чтение…");
                new SwingWorker<DefaultMutableTreeNode, Void>() {
                    @Override protected DefaultMutableTreeNode doInBackground() throws Exception { return read(file); }
                    @Override protected void done() {
                        choose.setEnabled(true);
                        try {
                            tree.setModel(new DefaultTreeModel(get()));
                            for (int row = 0; row < tree.getRowCount(); row++) tree.expandRow(row);
                            status.setText(file.getFileName().toString());
                        } catch (Exception ex) { status.setText("Ошибка XML"); JOptionPane.showMessageDialog(window, ex.getCause() == null ? ex.getMessage() : ex.getCause().getMessage()); }
                    }
                }.execute();
            });
            window.add(choose, BorderLayout.NORTH); window.add(new JScrollPane(tree)); window.add(status, BorderLayout.SOUTH);
            window.setSize(520, 480); window.setLocationRelativeTo(null); window.setVisible(true);
        });
    }
}
