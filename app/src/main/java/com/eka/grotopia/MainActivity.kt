package com.eka.grotopia

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : Activity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var credentialManager: CredentialManager
    private val db by lazy { FirebaseFirestore.getInstance() }
    private val activityScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var busy = false
    private var syncingUid: String? = null
    private var activeGameUid: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
        auth = FirebaseAuth.getInstance()
        credentialManager = CredentialManager.create(this)
        showCorrectScreen()
    }

    override fun onStart() {
        super.onStart()
        showCorrectScreen()
    }

    private fun showCorrectScreen() {
        if (!::auth.isInitialized) return
        val user = auth.currentUser
        if (user == null) {
            syncingUid = null
            activeGameUid = null
            showLoginScreen()
        } else {
            syncPlayerProfile(user)
        }
    }

    private fun showLoginScreen(message: String? = null) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 24, 32, 24)
            setBackgroundColor(Color.rgb(15, 22, 30))
        }
        val title = TextView(this).apply {
            text = "EKA GROTOPIA"
            textSize = 34f
            setTextColor(Color.rgb(104, 235, 157))
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Dunia petualanganmu menunggu."
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 28)
        }
        val loginButton = Button(this).apply {
            text = if (busy) "MENGHUBUNGKAN..." else "MASUK DENGAN GOOGLE"
            isEnabled = !busy
            setOnClickListener { beginGoogleSignIn() }
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(loginButton)
        if (message != null) root.addView(TextView(this).apply {
            text = message
            textSize = 13f
            setTextColor(Color.rgb(255, 190, 120))
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 0)
        })
        setContentView(root)
    }

    private fun beginGoogleSignIn() {
        if (busy) return
        busy = true
        showLoginScreen()
        activityScope.launch {
            try {
                val googleOption = GetGoogleIdOption.Builder()
                    .setServerClientId(getString(R.string.default_web_client_id))
                    .setFilterByAuthorizedAccounts(false)
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleOption)
                    .build()
                val result = credentialManager.getCredential(this@MainActivity, request)
                val credential = result.credential
                if (credential !is CustomCredential ||
                    credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) throw IllegalStateException("Jenis akun Google tidak dikenali.")
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val firebaseCredential = GoogleAuthProvider.getCredential(token, null)
                auth.signInWithCredential(firebaseCredential).addOnCompleteListener(this@MainActivity) { task ->
                    busy = false
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        if (user != null) syncPlayerProfile(user)
                        else showLoginScreen("Akun tidak ditemukan setelah login.")
                    } else {
                        showLoginScreen("Login gagal: ${task.exception?.localizedMessage ?: "coba lagi."}")
                    }
                }
            } catch (e: CancellationException) {
                busy = false
                showLoginScreen("Login dibatalkan.")
            } catch (e: GoogleIdTokenParsingException) {
                busy = false
                showLoginScreen("Token Google tidak dapat dibaca. Coba lagi.")
            } catch (e: GetCredentialException) {
                busy = false
                showLoginScreen("Login Google belum berhasil: ${e.localizedMessage ?: "coba lagi."}")
            } catch (e: Exception) {
                busy = false
                showLoginScreen("Terjadi kesalahan: ${e.localizedMessage ?: "coba lagi."}")
            }
        }
    }

    // Firestore path: ekaProfiles/{Firebase Auth UID}
    // UID is the stable player key used later by chat, presence and multiplayer.
    private fun syncPlayerProfile(user: FirebaseUser) {
        val uid = user.uid
        if (activeGameUid == uid || syncingUid == uid) return
        syncingUid = uid
        showSyncScreen("Menyimpan profil pemain...")
        val profileRef = db.collection("ekaProfiles").document(uid)
        profileRef.get().addOnSuccessListener { snapshot ->
            val profile = hashMapOf<String, Any>(
                "uid" to uid,
                "displayName" to (user.displayName ?: "Pemain"),
                "email" to (user.email ?: ""),
                "photoURL" to (user.photoUrl?.toString() ?: ""),
                "providerId" to (user.providerData.firstOrNull { it.providerId == "google.com" }?.providerId ?: "google.com"),
                "lastLoginAt" to FieldValue.serverTimestamp()
            )
            if (!snapshot.exists()) profile["createdAt"] = FieldValue.serverTimestamp()
            profileRef.set(profile, SetOptions.merge())
                .addOnSuccessListener {
                    syncingUid = null
                    activeGameUid = uid
                    showGameScreen()
                }
                .addOnFailureListener { error ->
                    syncingUid = null
                    showProfileSyncError(error.localizedMessage ?: "Periksa koneksi dan aturan Firestore.")
                }
        }.addOnFailureListener { error ->
            syncingUid = null
            showProfileSyncError(error.localizedMessage ?: "Tidak dapat membaca profil dari Firestore.")
        }
    }

    private fun showSyncScreen(message: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 24, 28, 24)
            setBackgroundColor(Color.rgb(15, 22, 30))
        }
        root.addView(TextView(this).apply {
            text = "EKA GROTOPIA"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(104, 235, 157))
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = message
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 0)
        })
        setContentView(root)
    }

    private fun showProfileSyncError(message: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 24, 28, 24)
            setBackgroundColor(Color.rgb(15, 22, 30))
        }
        root.addView(TextView(this).apply {
            text = "PROFIL BELUM TERSIMPAN"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(255, 190, 120))
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 14, 0, 18)
        })
        root.addView(Button(this).apply {
            text = "COBA LAGI"
            setOnClickListener { auth.currentUser?.let { syncPlayerProfile(it) } ?: showLoginScreen() }
        })
        root.addView(Button(this).apply {
            text = "KELUAR"
            setOnClickListener { signOut() }
        })
        setContentView(root)
    }

    private fun showGameScreen() {
        val user = auth.currentUser ?: run {
            showLoginScreen()
            return
        }
        val root = FrameLayout(this)
        root.addView(EkaGameView(this), FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))
        val signOut = Button(this).apply {
            text = "KELUAR"
            textSize = 11f
            setOnClickListener { signOut() }
        }
        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END
        ).apply { topMargin = 10; marginEnd = 14 }
        root.addView(signOut, params)
        setContentView(root)
        Toast.makeText(this, "Selamat datang, ${user.displayName ?: "Pemain"}!", Toast.LENGTH_SHORT).show()
    }

    private fun signOut() {
        auth.signOut()
        syncingUid = null
        activeGameUid = null
        showLoginScreen()
        activityScope.launch {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
                // Firebase session has already been closed.
            }
        }
    }

    override fun onDestroy() {
        activityScope.cancel()
        super.onDestroy()
    }
}
