package com.example.talknest

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.utils.FirebaseUtil.allGroupCollectionRefrence
import com.example.talknest.utils.FirebaseUtil.allUserCollectionRefrence
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.Timestamp
import java.util.*

class CreateGroupActivity : AppCompatActivity() {

    private lateinit var searchUser: EditText
    private lateinit var groupName: EditText
    private lateinit var usersRv: RecyclerView
    private lateinit var createBtn: Button

    private var adapter: User_Selection_item_Adapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_group)

        searchUser = findViewById(R.id.search_username_name_input)
        usersRv = findViewById(R.id.users_recycler)
        createBtn = findViewById(R.id.create_group_btn)
        groupName = findViewById(R.id.group_name)

        setupSearchRecyclerView()

        createBtn.setOnClickListener {
            val selected = adapter?.selectedUsers ?: emptyList()
            if (selected.isEmpty()) {
                Toast.makeText(this, "Please select at least one user", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val memberIds = selected.map { it.id }.toMutableList()
            if (!memberIds.contains(currentUserId())) {
                memberIds.add(currentUserId())
            }

            val gpName = groupName.text.toString().trim()
            if (gpName.isEmpty()) {
                Toast.makeText(this, "Please enter a group name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val groupId = UUID.randomUUID().toString()
            val group = GroupModel(
                groupId,
                gpName,
                currentUserId(),
                memberIds,
                Timestamp.now()
            )

            allGroupCollectionRefrence()
                .document(group.id)
                .set(group)
                .addOnSuccessListener {
                    Toast.makeText(this, "Group created!", Toast.LENGTH_SHORT).show()
                    val i = Intent(this, GroupChatActivity::class.java)
                    i.putExtra("groupId", group.id)
                    i.putExtra("groupName", gpName)
                    startActivity(i)
                    finish()
                }
        }

        searchUser.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(charSequence: CharSequence, start: Int, before: Int, count: Int) {
                val searchText = charSequence.toString()
                val query = if (searchText.isEmpty()) {
                    allUserCollectionRefrence().orderBy("name")
                } else {
                    allUserCollectionRefrence()
                        .orderBy("name")
                        .startAt(searchText)
                        .endAt(searchText + "\uf8ff")
                }

                val newOptions = FirestoreRecyclerOptions.Builder<User>()
                    .setQuery(query, User::class.java)
                    .build()

                adapter?.updateOptions(newOptions)
            }

            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable) {}
        })
    }

    private fun setupSearchRecyclerView() {
        val allUsersQuery = allUserCollectionRefrence().orderBy("name")

        val options = FirestoreRecyclerOptions.Builder<User>()
            .setQuery(allUsersQuery, User::class.java)
            .build()

        adapter = User_Selection_item_Adapter(options, this)
        usersRv.layoutManager = LinearLayoutManager(this)
        usersRv.adapter = adapter
        adapter?.startListening()
    }

    override fun onStart() {
        super.onStart()
        adapter?.startListening()
    }

    override fun onStop() {
        super.onStop()
        adapter?.stopListening()
    }

    override fun onResume() {
        super.onResume()
        adapter?.startListening()
    }
}
