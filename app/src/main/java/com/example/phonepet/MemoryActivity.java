package com.example.phonepet;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.phonepet.intelligence.memory.MemoryEntry;
import com.example.phonepet.intelligence.memory.MemoryStore;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

public class MemoryActivity extends AppCompatActivity {
    private MemoryStore memoryStore;
    private LinearLayout listContainer;
    private EditText searchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        memoryStore = new MemoryStore(this);
        buildScreen();
        refreshList("");
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(18));
        root.setBackgroundColor(0xFFF5F1FF);

        TextView title = new TextView(this);
        title.setText("遥的记忆");
        title.setTextSize(24);
        title.setTextColor(0xFF2E2A44);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(0, 0, 0, dp(6));
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("这里只管理你明确添加的本地记忆。未经确认的内容不会自动变成事实。");
        hint.setTextSize(13);
        hint.setTextColor(0xFF625C78);
        root.addView(hint);

        searchInput = new EditText(this);
        searchInput.setSingleLine(true);
        searchInput.setHint("搜索记忆");
        root.addView(searchInput, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)));

        Button addButton = new Button(this);
        addButton.setText("添加一条记忆");
        root.addView(addButton);
        addButton.setOnClickListener(v -> showMemoryDialog(null));

        Button clearButton = new Button(this);
        clearButton.setText("清空全部记忆");
        root.addView(clearButton);
        clearButton.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("清空全部记忆？")
                .setMessage("这会删除本机保存的所有记忆，且无法在应用内恢复。")
                .setNegativeButton("取消", null)
                .setPositiveButton("确认清空", (dialog, which) -> {
                    memoryStore.clearAll();
                    refreshList("");
                    Toast.makeText(this, "本地记忆已清空", Toast.LENGTH_SHORT).show();
                }).show());

        ScrollView scroll = new ScrollView(this);
        listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(0, dp(8), 0, dp(12));
        scroll.addView(listContainer);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        Button backButton = new Button(this);
        backButton.setText("返回");
        root.addView(backButton);
        backButton.setOnClickListener(v -> finish());

        setContentView(root);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                refreshList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
    }

    private void refreshList(String query) {
        listContainer.removeAllViews();
        List<MemoryEntry> entries = memoryStore.search(query, 200);
        if (entries.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(query == null || query.trim().isEmpty()
                    ? "还没有记忆。你可以添加第一条。"
                    : "没有找到匹配的记忆。");
            empty.setTextSize(15);
            empty.setTextColor(0xFF625C78);
            empty.setPadding(dp(8), dp(18), dp(8), dp(18));
            listContainer.addView(empty);
            return;
        }

        for (MemoryEntry entry : entries) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            card.setBackgroundColor(0xFFFFFFFF);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(10);
            listContainer.addView(card, cardParams);

            TextView metadata = new TextView(this);
            metadata.setText(typeLabel(entry.getType()) + " · "
                    + (entry.isUserConfirmed() ? "已确认" : "待确认"));
            metadata.setTextSize(12);
            metadata.setTextColor(entry.isUserConfirmed() ? 0xFF39745A : 0xFF9A6A24);
            card.addView(metadata);

            TextView body = new TextView(this);
            body.setText(entry.getContent());
            body.setTextSize(16);
            body.setTextColor(0xFF302B40);
            body.setPadding(0, dp(5), 0, dp(5));
            card.addView(body);

            TextView source = new TextView(this);
            source.setText("来源：" + entry.getSource() + " · "
                    + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    .format(new Date(entry.getCreatedAt())));
            source.setTextSize(11);
            source.setTextColor(0xFF777187);
            card.addView(source);

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            card.addView(actions);

            Button confirm = new Button(this);
            confirm.setText(entry.isUserConfirmed() ? "取消确认" : "确认");
            actions.addView(confirm, new LinearLayout.LayoutParams(0, dp(44), 1f));
            confirm.setOnClickListener(v -> {
                memoryStore.updateContent(entry.getId(), entry.getContent(), !entry.isUserConfirmed());
                refreshList(searchInput.getText().toString());
            });

            Button edit = new Button(this);
            edit.setText("编辑");
            actions.addView(edit, new LinearLayout.LayoutParams(0, dp(44), 1f));
            edit.setOnClickListener(v -> showMemoryDialog(entry));

            Button delete = new Button(this);
            delete.setText("删除");
            actions.addView(delete, new LinearLayout.LayoutParams(0, dp(44), 1f));
            delete.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("删除这条记忆？")
                    .setMessage("删除后无法在应用内恢复。")
                    .setNegativeButton("取消", null)
                    .setPositiveButton("删除", (dialog, which) -> {
                        memoryStore.delete(entry.getId());
                        refreshList(searchInput.getText().toString());
                    }).show());
        }
    }

    private void showMemoryDialog(MemoryEntry existing) {
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);

        Spinner typeSpinner = new Spinner(this);
        String[] types = {"事实", "事件", "偏好", "待验证推测"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);
        form.addView(typeSpinner);

        EditText contentInput = new EditText(this);
        contentInput.setHint("写下要保存的内容（最多 2000 字）");
        contentInput.setGravity(Gravity.TOP | Gravity.START);
        contentInput.setMinLines(3);
        contentInput.setMaxLines(6);
        form.addView(contentInput);

        CheckBox confirmed = new CheckBox(this);
        confirmed.setText("我确认这条记忆准确");
        form.addView(confirmed);

        if (existing != null) {
            typeSpinner.setSelection(typeIndex(existing.getType()));
            contentInput.setText(existing.getContent());
            confirmed.setChecked(existing.isUserConfirmed());
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "添加记忆" : "编辑记忆")
                .setView(form)
                .setNegativeButton("取消", null)
                .setPositiveButton("保存", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String content = contentInput.getText().toString().trim();
                    if (content.isEmpty() || content.length() > 2000) {
                        contentInput.setError("内容需为 1–2000 个字符");
                        return;
                    }
                    if (existing == null) {
                        MemoryEntry entry = new MemoryEntry(0, typeAt(typeSpinner.getSelectedItemPosition()),
                                content, "user_input", System.currentTimeMillis(), 80, confirmed.isChecked());
                        memoryStore.add(entry);
                    } else {
                        memoryStore.updateContent(existing.getId(), content, confirmed.isChecked());
                        memoryStore.updateType(existing.getId(),
                                typeAt(typeSpinner.getSelectedItemPosition()));
                    }
                    dialog.dismiss();
                    refreshList(searchInput.getText().toString());
                    Toast.makeText(this, "记忆已保存", Toast.LENGTH_SHORT).show();
                }));
        dialog.show();
    }

    private int typeIndex(MemoryEntry.Type type) {
        switch (type) {
            case EVENT: return 1;
            case PREFERENCE: return 2;
            case HYPOTHESIS: return 3;
            default: return 0;
        }
    }

    private MemoryEntry.Type typeAt(int index) {
        switch (index) {
            case 1: return MemoryEntry.Type.EVENT;
            case 2: return MemoryEntry.Type.PREFERENCE;
            case 3: return MemoryEntry.Type.HYPOTHESIS;
            default: return MemoryEntry.Type.FACT;
        }
    }

    private String typeLabel(MemoryEntry.Type type) {
        switch (type) {
            case EVENT: return "事件";
            case PREFERENCE: return "偏好";
            case HYPOTHESIS: return "待验证推测";
            default: return "事实";
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        memoryStore.close();
        super.onDestroy();
    }
}
