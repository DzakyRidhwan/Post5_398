package com.jacky.a398post5

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PostAdapter(
    private val context: Context,
    private val postList: MutableList<Post>,
    private val onEditClickListener: (position: Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPostAvatar: ImageView = view.findViewById(R.id.ivPostAvatar)
        val tvPostUsername: TextView = view.findViewById(R.id.tvPostUsername)
        val ivMoreOptions: ImageView = view.findViewById(R.id.ivMoreOptions)
        val ivPostImage: ImageView = view.findViewById(R.id.ivPostImage)
        val tvPostCaption: TextView = view.findViewById(R.id.tvPostCaption)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return postList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = postList[position]

        holder.tvPostUsername.text = post.username
        holder.tvPostCaption.text = post.caption

        Glide.with(context)
            .load(R.drawable.ic_person)
            .circleCrop()
            .into(holder.ivPostAvatar)

        Glide.with(context)
            .load(post.imageUrl)
            .into(holder.ivPostImage)

        holder.ivMoreOptions.setOnClickListener { view ->
            showPopupMenu(view, position)
        }
    }

    private fun showPopupMenu(view: View, position: Int) {
        val popupMenu = PopupMenu(context, view)
        popupMenu.inflate(R.menu.menu_post_options)

        popupMenu.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_edit -> {
                    onEditClickListener(position)
                    true
                }
                R.id.menu_delete -> {
                    postList.removeAt(position)
                    notifyItemRemoved(position)
                    Toast.makeText(context, "Post dihapus", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }

        popupMenu.show()
    }
}