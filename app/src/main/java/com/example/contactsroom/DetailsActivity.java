package com.example.contactsroom.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.contactsroom.R;
import com.example.contactsroom.data.Contact;
import com.example.contactsroom.viewmodel.ContactViewModel;

public class DetailsActivity extends AppCompatActivity {

    public static final String EXTRA_CONTACT_ID = "extra_contact_id";

    private ContactViewModel viewModel;
    private Contact currentContact;
    private EditText etName, etPhone, etEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        etName = findViewById(R.id.etDetailName);
        etPhone = findViewById(R.id.etDetailPhone);
        etEmail = findViewById(R.id.etDetailEmail);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);
        Button btnCall = findViewById(R.id.btnCall);

        int contactId = getIntent().getIntExtra(EXTRA_CONTACT_ID, -1);
        if (contactId == -1) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        viewModel.getContactById(contactId).observe(this, contact -> {
            if (contact != null) {
                currentContact = contact;
                etName.setText(contact.getName());
                etPhone.setText(contact.getPhone());
                etEmail.setText(contact.getEmail());
            }
        });

        btnUpdate.setOnClickListener(v -> {
            if (currentContact == null) return;
            currentContact.setName(etName.getText().toString().trim());
            currentContact.setPhone(etPhone.getText().toString().trim());
            currentContact.setEmail(etEmail.getText().toString().trim());
            viewModel.update(currentContact);
            Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnDelete.setOnClickListener(v -> {
            if (currentContact == null) return;
            viewModel.delete(currentContact);
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCall.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            if (!phone.isEmpty()) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
                startActivity(dialIntent);
            }
        });
    }
}
