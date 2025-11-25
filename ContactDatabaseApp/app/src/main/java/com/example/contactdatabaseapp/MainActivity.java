// MainActivity.java
package com.example.contactdatabaseapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerViewContacts;
    private ContactAdapter contactAdapter;
    private FloatingActionButton fabAddContact;
    private TextView textViewContactCount;
    private LinearLayout emptyStateLayout;

    private ContactDatabase database;
    private ContactDao contactDao;

    // Available avatars (using Android built-in icons)
    private int[] availableAvatars = {
            R.drawable.liver1,
            R.drawable.liver2,
            R.drawable.liver3,
            R.drawable.liver4,
            R.drawable.liver5,
            R.drawable.liver6,
            R.drawable.liver7,
            R.drawable.liver8,
            R.drawable.liver9,
            R.drawable.liver10
    };

    private int selectedAvatarResourceId = android.R.drawable.ic_menu_gallery;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        database = ContactDatabase.getInstance(this);
        contactDao = database.contactDao();

        // Initialize views
        initializeViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Load contacts
        loadContacts();

        // Setup FAB click listener
        fabAddContact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddContactDialog();
            }
        });
    }

    /**
     * Initialize all views
     */
    private void initializeViews() {
        recyclerViewContacts = findViewById(R.id.recyclerViewContacts);
        fabAddContact = findViewById(R.id.fabAddContact);
        textViewContactCount = findViewById(R.id.textViewContactCount);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
    }

    /**
     * Setup RecyclerView with adapter
     */
    private void setupRecyclerView() {
        contactAdapter = new ContactAdapter();
        recyclerViewContacts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewContacts.setAdapter(contactAdapter);

        // Set item click listener
        contactAdapter.setOnContactClickListener(new ContactAdapter.OnContactClickListener() {
            @Override
            public void onContactClick(Contact contact) {
                showEditContactDialog(contact);
            }

            @Override
            public void onDeleteClick(Contact contact) {
                showDeleteConfirmation(contact);
            }
        });
    }

    /**
     * Load all contacts from database
     */
    private void loadContacts() {
        List<Contact> contacts = contactDao.getAllContacts();
        contactAdapter.setContacts(contacts);

        // Update UI
        updateContactCount(contacts.size());
        updateEmptyState(contacts.isEmpty());
    }

    /**
     * Update contact count text
     */
    private void updateContactCount(int count) {
        String text = count + (count == 1 ? " contact" : " contacts");
        textViewContactCount.setText(text);
    }

    /**
     * Show/hide empty state
     */
    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerViewContacts.setVisibility(View.GONE);
            emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            recyclerViewContacts.setVisibility(View.VISIBLE);
            emptyStateLayout.setVisibility(View.GONE);
        }
    }

    /**
     * Show dialog to add new contact
     */
    private void showAddContactDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Get views from dialog
        TextView dialogTitle = dialogView.findViewById(R.id.textViewDialogTitle);
        ImageView imageViewSelectedAvatar = dialogView.findViewById(R.id.imageViewSelectedAvatar);
        Button btnChooseAvatar = dialogView.findViewById(R.id.btnChooseAvatar);
        EditText editTextName = dialogView.findViewById(R.id.editTextName);
        EditText editTextPhone = dialogView.findViewById(R.id.editTextPhone);
        EditText editTextEmail = dialogView.findViewById(R.id.editTextEmail);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        dialogTitle.setText("Add New Contact");
        selectedAvatarResourceId = android.R.drawable.ic_menu_gallery;
        imageViewSelectedAvatar.setImageResource(selectedAvatarResourceId);

        // Choose avatar button
        btnChooseAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAvatarSelector(imageViewSelectedAvatar);
            }
        });

        // Save button with validation
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get input values
                String name = editTextName.getText().toString().trim();
                String phone = editTextPhone.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();

                // Validate inputs
                if (!validateContactInput(editTextName, editTextPhone, editTextEmail, name, phone, email)) {
                    return; // Stop if validation fails
                }

                // Create and insert contact
                Contact contact = new Contact(name, phone, email, selectedAvatarResourceId);
                contactDao.insert(contact);

                // Reload contacts
                loadContacts();

                Toast.makeText(MainActivity.this,
                        getString(R.string.toast_saved),
                        Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        // Cancel button
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    /**
     * Show dialog to edit existing contact
     */
    private void showEditContactDialog(Contact contact) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Get views from dialog
        TextView dialogTitle = dialogView.findViewById(R.id.textViewDialogTitle);
        ImageView imageViewSelectedAvatar = dialogView.findViewById(R.id.imageViewSelectedAvatar);
        Button btnChooseAvatar = dialogView.findViewById(R.id.btnChooseAvatar);
        EditText editTextName = dialogView.findViewById(R.id.editTextName);
        EditText editTextPhone = dialogView.findViewById(R.id.editTextPhone);
        EditText editTextEmail = dialogView.findViewById(R.id.editTextEmail);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        // Set existing data
        dialogTitle.setText("Edit Contact");
        btnSave.setText(getString(R.string.btn_update));
        selectedAvatarResourceId = contact.getAvatarResourceId();
        imageViewSelectedAvatar.setImageResource(selectedAvatarResourceId);
        editTextName.setText(contact.getName());
        editTextPhone.setText(contact.getPhone());
        editTextEmail.setText(contact.getEmail());

        // Choose avatar button
        btnChooseAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAvatarSelector(imageViewSelectedAvatar);
            }
        });

        // Update button with validation
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Get input values
                String name = editTextName.getText().toString().trim();
                String phone = editTextPhone.getText().toString().trim();
                String email = editTextEmail.getText().toString().trim();

                // Validate inputs
                if (!validateContactInput(editTextName, editTextPhone, editTextEmail, name, phone, email)) {
                    return; // Stop if validation fails
                }

                // Update contact
                contact.setName(name);
                contact.setPhone(phone);
                contact.setEmail(email);
                contact.setAvatarResourceId(selectedAvatarResourceId);
                contactDao.update(contact);

                // Reload contacts
                loadContacts();

                Toast.makeText(MainActivity.this,
                        getString(R.string.toast_updated),
                        Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        // Cancel button
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    /**
     * Show avatar selector dialog
     */
    private void showAvatarSelector(ImageView targetImageView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_avatar_selector, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Setup RecyclerView for avatars
        RecyclerView recyclerViewAvatars = dialogView.findViewById(R.id.recyclerViewAvatars);
        Button btnCancelAvatar = dialogView.findViewById(R.id.btnCancelAvatar);

        recyclerViewAvatars.setLayoutManager(new GridLayoutManager(this, 3));
        AvatarAdapter avatarAdapter = new AvatarAdapter(availableAvatars);
        recyclerViewAvatars.setAdapter(avatarAdapter);

        // Set avatar click listener
        avatarAdapter.setOnAvatarClickListener(new AvatarAdapter.OnAvatarClickListener() {
            @Override
            public void onAvatarClick(int avatarResourceId) {
                selectedAvatarResourceId = avatarResourceId;
                targetImageView.setImageResource(avatarResourceId);
                dialog.dismiss();
            }
        });

        // Cancel button
        btnCancelAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    /**
     * Show delete confirmation dialog
     */
    private void showDeleteConfirmation(Contact contact) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete " + contact.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    contactDao.delete(contact);
                    loadContacts();
                    Toast.makeText(MainActivity.this,
                            getString(R.string.toast_deleted),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Validate contact input fields
     * @return true if all validations pass, false otherwise
     */
    private boolean validateContactInput(EditText editTextName, EditText editTextPhone,
                                         EditText editTextEmail, String name,
                                         String phone, String email) {
        boolean isValid = true;

        // Clear previous errors
        editTextName.setError(null);
        editTextPhone.setError(null);
        editTextEmail.setError(null);

        // Validate name
        if (name.isEmpty()) {
            editTextName.setError("Name is required");
            editTextName.requestFocus();
            isValid = false;
        } else if (name.length() < 2) {
            editTextName.setError("Name must be at least 2 characters");
            editTextName.requestFocus();
            isValid = false;
        } else if (!name.matches("[a-zA-Z ]+")) {
            editTextName.setError("Name can only contain letters and spaces");
            editTextName.requestFocus();
            isValid = false;
        }

        // Validate phone
        if (phone.isEmpty()) {
            editTextPhone.setError("Phone number is required");
            if (isValid) editTextPhone.requestFocus();
            isValid = false;
        } else if (!phone.matches("^[+]?[0-9]{10,15}$")) {
            editTextPhone.setError("Invalid phone number format (10-15 digits)");
            if (isValid) editTextPhone.requestFocus();
            isValid = false;
        }

        // Validate email
        if (email.isEmpty()) {
            editTextEmail.setError("Email is required");
            if (isValid) editTextEmail.requestFocus();
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setError("Invalid email format");
            if (isValid) editTextEmail.requestFocus();
            isValid = false;
        }

        // Show toast for general error
        if (!isValid) {
            Toast.makeText(this, "Please fix the errors above", Toast.LENGTH_SHORT).show();
        }

        return isValid;
    }
}