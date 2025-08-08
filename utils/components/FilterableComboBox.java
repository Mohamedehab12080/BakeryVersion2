package bakery.utils.components;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;

public class FilterableComboBox<T> {

    private final JComboBox<T> comboBox;
    private List<T> allItems;
    private ItemSelectionListener<T> selectionListener;
    private boolean isFiltering = false;

    public interface ItemSelectionListener<T> {

        void onItemSelected(T selectedItem);
    }

    public FilterableComboBox(JComboBox<T> comboBox) {
        this.comboBox = comboBox;
        this.allItems = new ArrayList<>();
        this.comboBox.setEditable(true);
        setupAutoFilter();
    }

    public void setItems(List<T> items) {
        this.allItems = new ArrayList<>(items);
        refreshComboBox("");
    }

    public void addItem(T item) {
        this.allItems.add(item);
        refreshComboBox("");
    }

    public void removeItem(T item) {
        if (allItems.remove(item)) {
            refreshComboBox("");
        }
    }

    public void clear() {
        this.allItems.clear();
        comboBox.removeAllItems();
    }

public void setSelectionListener(ItemSelectionListener<T> listener) {
    this.selectionListener = listener;

    comboBox.addItemListener(e -> {
        if (isFiltering || selectionListener == null) return;

        if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
            Object selected = e.getItem();

            if (selected != null && allItems.contains(selected)) {
                @SuppressWarnings("unchecked")
                T typedSelected = (T) selected;
                selectionListener.onItemSelected(typedSelected);
            }
        }
    });

    // Add this block to trigger selection for same item
    comboBox.addActionListener(e -> {
        if (isFiltering || selectionListener == null) return;

        Object selected = comboBox.getSelectedItem();
        if (selected != null && allItems.contains(selected)) {
            @SuppressWarnings("unchecked")
            T typedSelected = (T) selected;
            selectionListener.onItemSelected(typedSelected);
        }
    });
}


    private void setupAutoFilter() {
        JTextField editor = (JTextField) comboBox.getEditor().getEditorComponent();
        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String input = editor.getText();
                refreshComboBox(input);
            }
        });
    }

    private void refreshComboBox(String query) {
        isFiltering = true;
        comboBox.removeAllItems();
        for (T item : allItems) {
            if (item != null && item.toString().toLowerCase().contains(query.toLowerCase())) {
                comboBox.addItem(item);
            } else if (item == null && query.isEmpty()) {
                comboBox.addItem(null); // only add null as "Select" if no query
            }
        }

        comboBox.getEditor().setItem(query);

        if (comboBox.isShowing()) {
            comboBox.setPopupVisible(true);
        }

        isFiltering = false;
    }

    public JComboBox<T> getComboBox() {
        return comboBox;
    }
}
