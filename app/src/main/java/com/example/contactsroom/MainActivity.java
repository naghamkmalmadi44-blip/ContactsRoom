package com.example.contactsroom.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.contactsroom.R;
import com.example.contactsroom.data.Contact;
import com.example.contactsroom.viewmodel.ContactViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "contacts_prefs";
    private static final String KEY_IS_GRID = "is_grid_layout";

    private ContactViewModel viewModel;
    private ContactAdapter adapter;
    private RecyclerView recyclerView;
    private Button btnToggleLayout;
    private boolean isGridLayout = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        isGridLayout = prefs.getBoolean(KEY_IS_GRID, false);

        recyclerView = findViewById(R.id.recyclerContacts);
        btnToggleLayout = findViewById(R.id.btnToggleLayout);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        adapter = new ContactAdapter(contact -> {
            Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
            intent.putExtra(DetailsActivity.EXTRA_CONTACT_ID, contact.getId());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
        applyLayoutManager();

        viewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        viewModel.getAllContacts().observe(this, contacts -> adapter.setContacts(contacts));

        btnToggleLayout.setOnClickListener(v -> {
            isGridLayout = !isGridLayout;
            prefs.edit().putBoolean(KEY_IS_GRID, isGridLayout).apply();
            applyLayoutManager();
            Toast.makeText(this, isGridLayout ? "Grid View" : "Linear View", Toast.LENGTH_SHORT).show();
        });

        fabAdd.setOnClickListener(v -> showAddContactDialog());

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                Contact deleted = adapter.getContactAt(vh.getAdapterPosition());
                viewModel.delete(deleted);
                Toast.makeText(MainActivity.this, "Deleted: " + deleted.getName(), Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void applyLayoutManager() {
        if (isGridLayout) {
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            btnToggleLayout.setText("Linear");
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            btnToggleLayout.setText("Grid");
        }
    }

    private void showAddContactDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_contact, null);
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);

        new AlertDialog.Builder(this)
                .setTitle("Add Contact")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Name and Phone are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Contact c = new Contact(name, phone, email, android.R.drawable.sym_def_app_icon);
                    viewModel.insert(c);
                    Toast.makeText(this, "Contact saved", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
