package com.example.talknest

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.User_Selection_item_Adapter.User_Selection_item_ViewHolder
import com.example.talknest.utils.AndroidUtil.setProfilePic
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.example.talknest.utils.FirebaseUtil.getOtherProfilePicStorageRef
import com.firebase.ui.firestore.FirestoreRecyclerAdapter
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.android.gms.tasks.Task

class User_Selection_item_Adapter(
    options: FirestoreRecyclerOptions<User?>,
    private val context: Context
) :
    FirestoreRecyclerAdapter<User, User_Selection_item_ViewHolder>(options) {
    private val selectedUsers: MutableList<User> = ArrayList() // keep track of selected members

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): User_Selection_item_ViewHolder {
        val UserView =
            LayoutInflater.from(context).inflate(R.layout.user_selection_item, parent, false)
        return User_Selection_item_ViewHolder(UserView)
    }

    override fun onBindViewHolder(
        holder: User_Selection_item_ViewHolder,
        position: Int,
        usermodel: User
    ) {
        holder.userName.text = usermodel.name

        if (usermodel.id == currentUserId()) {
            holder.userName.text = usermodel.name + " (Me)"
        }

        getOtherProfilePicStorageRef(usermodel.id!!).downloadUrl
            .addOnCompleteListener { t: Task<Uri?> ->
                if (t.isSuccessful) {
                    val uri = t.result
                    setProfilePic(context, uri, holder.userImage)
                }
            }


        holder.checkbtn.buttonTintList = ContextCompat.getColorStateList(context, R.color.purple)

        // Checkbox handling
        holder.checkbtn.setOnCheckedChangeListener(null) // avoid weird recycling issues
        holder.checkbtn.isChecked = selectedUsers.contains(usermodel)

        holder.checkbtn.setOnCheckedChangeListener { buttonView: CompoundButton?, isChecked: Boolean ->
            if (isChecked) {
                if (!selectedUsers.contains(usermodel)) {
                    selectedUsers.add(usermodel)
                }
            } else {
                selectedUsers.remove(usermodel)
            }
        }

        // 🔹 Remove "open chat on click" since this is for selecting members
        holder.itemView.setOnClickListener { v: View? -> holder.checkbtn.performClick() }
    }

    // Expose selected users
    fun getSelectedUsers(): List<User> {
        return selectedUsers
    }


    class User_Selection_item_ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var userName: TextView =
            itemView.findViewById(R.id.username)
        var userImage: ImageView =
            itemView.findViewById(R.id.profile_picture_image_view)
        var checkbtn: CheckBox = itemView.findViewById(R.id.checkbox)
    }
}
