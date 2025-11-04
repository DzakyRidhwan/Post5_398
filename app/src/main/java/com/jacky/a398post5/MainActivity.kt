package com.jacky.a398post5

import com.jacky.a398post5.Post
import com.jacky.a398post5.PostAdapter
import com.jacky.a398post5.User
import com.jacky.a398post5.UserAdapter
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private var userList = mutableListOf<User>()

    private lateinit var rvPosts: RecyclerView
    private lateinit var postAdapter: PostAdapter
    private var postList = mutableListOf<Post>()

    private var selectedImageUri: Uri? = null
    private var dialogView: View? = null
    private var currentDialog: AlertDialog? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            dialogView?.findViewById<ImageView>(R.id.ivImagePreview)?.apply {
                setImageURI(it)
                visibility = View.VISIBLE
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rvUsers = findViewById(R.id.rvUsers)
        loadDummyUsers()
        userAdapter = UserAdapter(userList)
        rvUsers.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvUsers.adapter = userAdapter

        rvPosts = findViewById(R.id.rvPosts)
        postAdapter = PostAdapter(this, postList, onEditClickListener = { position ->
            val postToEdit = postList[position]
            showEditPostDialog(position, postToEdit)
        })
        rvPosts.layoutManager = LinearLayoutManager(this)
        rvPosts.adapter = postAdapter

        val fabAdd: FloatingActionButton = findViewById(R.id.fabAdd)
        fabAdd.setOnClickListener {
            showCreatePostDialog()
        }
    }

    private fun showCreatePostDialog() {
        dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_post, null)

        val etUsername = dialogView!!.findViewById<TextInputEditText>(R.id.etUsername)
        val etCaption = dialogView!!.findViewById<TextInputEditText>(R.id.etCaption)
        val btnTambahGambar = dialogView!!.findViewById<Button>(R.id.btnTambahGambar)
        val btnBatal = dialogView!!.findViewById<Button>(R.id.btnBatal)
        val btnSimpan = dialogView!!.findViewById<Button>(R.id.btnSimpan)

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        currentDialog = builder.create()

        currentDialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        btnTambahGambar.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        btnBatal.setOnClickListener {
            currentDialog?.dismiss()
        }

        btnSimpan.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isEmpty()) {
                etUsername.error = "Username tidak boleh kosong"
                return@setOnClickListener
            }
            if (caption.isEmpty()) {
                etCaption.error = "Caption tidak boleh kosong"
                return@setOnClickListener
            }
            if (selectedImageUri == null) {
                Snackbar.make(rvPosts, "Silakan pilih gambar", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val newPost = Post(username, caption, selectedImageUri!!)

            postList.add(0, newPost)

            postAdapter.notifyItemInserted(0)

            rvPosts.scrollToPosition(0)

            currentDialog?.dismiss()

            Snackbar.make(rvPosts, "Post tersimpan", Snackbar.LENGTH_SHORT).show()
        }

        currentDialog?.setOnDismissListener {
            selectedImageUri = null
            dialogView = null
            currentDialog = null
        }

        currentDialog?.show()
    }

    private fun showEditPostDialog(position: Int, postToEdit: Post) {
        dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_post, null)

        val tvDialogTitle = dialogView!!.findViewById<TextView>(R.id.tvDialogTitle)
        val etUsername = dialogView!!.findViewById<TextInputEditText>(R.id.etUsername)
        val etCaption = dialogView!!.findViewById<TextInputEditText>(R.id.etCaption)
        val btnTambahGambar = dialogView!!.findViewById<Button>(R.id.btnTambahGambar)
        val ivImagePreview = dialogView!!.findViewById<ImageView>(R.id.ivImagePreview)
        val btnBatal = dialogView!!.findViewById<Button>(R.id.btnBatal)
        val btnSimpan = dialogView!!.findViewById<Button>(R.id.btnSimpan)

        tvDialogTitle.text = "Edit Post"
        etUsername.setText(postToEdit.username)
        etCaption.setText(postToEdit.caption)

        Glide.with(this).load(postToEdit.imageUrl).into(ivImagePreview)
        ivImagePreview.visibility = View.VISIBLE

        selectedImageUri = postToEdit.imageUrl

        btnSimpan.text = "Update"

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        currentDialog = builder.create()

        currentDialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        btnTambahGambar.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        btnBatal.setOnClickListener {
            currentDialog?.dismiss()
        }

        btnSimpan.setOnClickListener {
            val newUsername = etUsername.text.toString().trim()
            val newCaption = etCaption.text.toString().trim()

            if (newUsername.isEmpty()) {
                etUsername.error = "Username tidak boleh kosong"
                return@setOnClickListener
            }
            if (newCaption.isEmpty()) {
                etCaption.error = "Caption tidak boleh kosong"
                return@setOnClickListener
            }
            if (selectedImageUri == null) {
                Snackbar.make(rvPosts, "Gambar tidak valid", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val updatedPost = postList[position]
            updatedPost.username = newUsername
            updatedPost.caption = newCaption
            updatedPost.imageUrl = selectedImageUri!!

            postAdapter.notifyItemChanged(position)

            currentDialog?.dismiss()

            Snackbar.make(rvPosts, "Post diperbarui", Snackbar.LENGTH_SHORT).show()
        }

        currentDialog?.setOnDismissListener {
            selectedImageUri = null
            dialogView = null
            currentDialog = null
        }

        currentDialog?.show()
    }


    private fun loadDummyUsers() {
        userList.add(User("Pablo", R.color.avatar_1_Purbaya))
        userList.add(User("Escobar", R.color.avatar_2_Yudhi))
        userList.add(User("Gaviria", R.color.avatar_3_Sadewa))
        userList.add(User("Cristiano", R.color.avatar_4_Teddy))
        userList.add(User("Ronaldo", R.color.avatar_5_Mahendra))
        userList.add(User("Julian", R.color.avatar_1_Purbaya))
        userList.add(User("Caesar", R.color.avatar_2_Yudhi))
        userList.add(User("Alexander", R.color.avatar_3_Sadewa))
    }
}