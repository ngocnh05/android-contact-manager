package com.example.contactmanager;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private final ExecutorService worker =
            Executors.newSingleThreadExecutor();

    private ContactDbHelper db;

    private EditText nameInput;
    private EditText phoneInput;

    private Button add;
    private Button update;
    private Button delete;
    private Button clear;

    private TextView status;
    private ListView list;

    private ArrayAdapter<Contact> adapter;

    private Long selectedId;

    @Override
    protected void onCreate(Bundle state) {

        super.onCreate(state);

        WindowCompat.setDecorFitsSystemWindows(
                getWindow(), false
        );

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.root),
                (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                                    | WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return insets;
                }
        );

        // Khởi tạo database
        db = new ContactDbHelper(this);

        // Ánh xạ giao diện
        nameInput = findViewById(R.id.edtName);
        phoneInput = findViewById(R.id.edtPhone);

        add = findViewById(R.id.btnAdd);
        update = findViewById(R.id.btnUpdate);
        delete = findViewById(R.id.btnDelete);
        clear = findViewById(R.id.btnClear);

        status = findViewById(R.id.txtStatus);
        list = findViewById(R.id.listContacts);

        // Khởi tạo Adapter
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1
        );

        list.setAdapter(adapter);

        // Chọn bản ghi trong danh sách
        list.setOnItemClickListener(
                (parent, row, position, itemId) -> {

                    Contact contact = adapter.getItem(position);

                    if (contact == null) {
                        return;
                    }

                    selectedId = contact.id;

                    nameInput.setText(contact.name);
                    phoneInput.setText(contact.phone);

                    status.setText(
                            "Đang chọn #" + contact.id + "."
                    );

                    setBusy(false);
                }
        );

        // Sự kiện các nút
        add.setOnClickListener(view -> save());

        update.setOnClickListener(view -> save());

        delete.setOnClickListener(
                view -> confirmDelete()
        );

        clear.setOnClickListener(view -> {

            resetForm();

            status.setText(countMessage());

            setBusy(false);
        });

        // Đọc dữ liệu khi mở ứng dụng
        runDatabase(() -> "");
    }

    // Thêm hoặc sửa dữ liệu
    private void save() {

        String name = nameInput.getText()
                .toString()
                .trim();

        String phone = phoneInput.getText()
                .toString()
                .trim();

        if (name.isEmpty()) {

            nameInput.setError("Nhập họ và tên.");

            nameInput.requestFocus();

            return;
        }

        if (!phone.matches("\\+?[0-9]{3,15}")) {

            phoneInput.setError(
                    "Nhập 3–15 chữ số, có thể bắt đầu bằng +."
            );

            phoneInput.requestFocus();

            return;
        }

        Long id = selectedId;

        if (id == null) {

            runDatabase(
                    () -> "Đã thêm #" + db.insert(name, phone) + ". "
            );

        } else {

            runDatabase(
                    () -> db.update(id, name, phone) == 1
                            ? "Đã sửa #" + id + ". "
                            : "Bản ghi không còn tồn tại. "
            );
        }
    }

    // Xác nhận trước khi xóa
    private void confirmDelete() {

        Long id = selectedId;

        if (id == null) {
            return;
        }

        new AlertDialog.Builder(this)

                .setTitle("Xóa bản ghi #" + id + "?")

                .setMessage(
                        "Thao tác này sẽ xóa bản ghi khỏi cơ sở dữ liệu."
                )

                .setNegativeButton("Hủy", null)

                .setPositiveButton(
                        "Xóa",
                        (dialog, which) -> {

                            runDatabase(
                                    () -> db.delete(id) == 1
                                            ? "Đã xóa #" + id + ". "
                                            : "Bản ghi không còn tồn tại. "
                            );
                        }
                )

                .show();
    }

    // Giao diện xử lý thao tác database
    private interface DatabaseAction {

        String run();
    }

    // Thực hiện các thao tác SQLite
    private void runDatabase(DatabaseAction action) {

        setBusy(true);

        status.setText("Đang xử lý…");

        worker.execute(() -> {

            try {

                String message = action.run();

                List<Contact> rows = db.findAll();

                runOnUiThread(() -> {

                    if (isDestroyed() || isFinishing()) {
                        return;
                    }

                    adapter.clear();

                    adapter.addAll(rows);

                    resetForm();

                    setBusy(false);

                    status.setText(
                            message + countMessage()
                    );
                });

            } catch (RuntimeException error) {

                Log.e(
                        "ContactManager",
                        "Database operation failed",
                        error
                );

                runOnUiThread(() -> {

                    if (isDestroyed() || isFinishing()) {
                        return;
                    }

                    adapter.clear();

                    resetForm();

                    setBusy(false);

                    status.setText(
                            "Lỗi dữ liệu. Mở lại ứng dụng để kiểm tra."
                    );
                });
            }
        });
    }

    // Đếm số bản ghi
    private String countMessage() {

        int count = adapter.getCount();

        return count == 0
                ? "Chưa có bản ghi."
                : count + " bản ghi.";
    }

    // Đặt lại form
    private void resetForm() {

        selectedId = null;

        nameInput.setError(null);
        phoneInput.setError(null);

        nameInput.setText("");
        phoneInput.setText("");

        nameInput.clearFocus();
        phoneInput.clearFocus();
    }

    // Khóa hoặc mở các điều khiển
    private void setBusy(boolean busy) {

        nameInput.setEnabled(!busy);
        phoneInput.setEnabled(!busy);

        add.setEnabled(!busy && selectedId == null);

        update.setEnabled(!busy && selectedId != null);

        delete.setEnabled(!busy && selectedId != null);

        clear.setEnabled(!busy);

        list.setEnabled(!busy);
    }

    @Override
    protected void onDestroy() {

        worker.execute(db::close);

        worker.shutdown();

        super.onDestroy();
    }
}