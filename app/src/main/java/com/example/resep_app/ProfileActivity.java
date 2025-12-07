package com.example.resep_app;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail;
    private Button btnEditProfile, btnChangePassword, btnDeleteAccount;
    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference userRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        userRef = FirebaseDatabase.getInstance().getReference("users");

        tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);

        if (currentUser != null) {
            tvEmail.setText(currentUser.getEmail());
            loadUserData();
        }

        btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, EditProfileActivity.class));
        });

        btnChangePassword.setOnClickListener(v -> changePassword());
        btnDeleteAccount.setOnClickListener(v -> deleteAccount());
    }

    private void loadUserData() {
        userRef.child(currentUser.getUid()).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    if (name != null && !name.isEmpty()) {
                        tvName.setText(name);
                    } else {
                        tvName.setText("Nama belum diatur");
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ProfileActivity.this,
                        "Gagal memuat data profil", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void changePassword() {
        new AlertDialog.Builder(this)
                .setTitle("Ubah Password")
                .setMessage("Link untuk mengubah password akan dikirim ke email Anda")
                .setPositiveButton("Kirim", (dialog, which) -> {
                    if (currentUser != null && currentUser.getEmail() != null) {
                        mAuth.sendPasswordResetEmail(currentUser.getEmail())
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(ProfileActivity.this,
                                                "Email reset password telah dikirim",
                                                Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(ProfileActivity.this,
                                                "Gagal mengirim email reset",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void deleteAccount() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Akun")
                .setMessage("Apakah Anda yakin ingin menghapus akun? Semua data akan hilang.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    // Hapus semua resep user terlebih dahulu
                    DatabaseReference recipesRef = FirebaseDatabase.getInstance()
                            .getReference("recipes");

                    recipesRef.orderByChild("userId").equalTo(currentUser.getUid())
                            .addListenerForSingleValueEvent(new ValueEventListener() {
                                @Override
                                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                                        snapshot.getRef().removeValue();
                                    }
                                    // Hapus data user
                                    userRef.child(currentUser.getUid()).removeValue()
                                            .addOnCompleteListener(task -> {
                                                if (task.isSuccessful()) {
                                                    // Hapus akun
                                                    currentUser.delete()
                                                            .addOnCompleteListener(task1 -> {
                                                                if (task1.isSuccessful()) {
                                                                    Toast.makeText(ProfileActivity.this,
                                                                            "Akun berhasil dihapus",
                                                                            Toast.LENGTH_SHORT).show();
                                                                    mAuth.signOut();
                                                                    startActivity(new Intent(ProfileActivity.this,
                                                                            LoginActivity.class));
                                                                    finishAffinity();
                                                                } else {
                                                                    Toast.makeText(ProfileActivity.this,
                                                                            "Gagal menghapus akun: " +
                                                                                    task1.getException().getMessage(),
                                                                            Toast.LENGTH_SHORT).show();
                                                                }
                                                            });
                                                } else {
                                                    Toast.makeText(ProfileActivity.this,
                                                            "Gagal menghapus data user",
                                                            Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError databaseError) {
                                    Toast.makeText(ProfileActivity.this,
                                            "Gagal menghapus data resep",
                                            Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
