package com.example.talknest

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.utils.FirebaseUtil.allUserCollectionRefrence
import com.firebase.ui.firestore.FirestoreRecyclerOptions

class SearchUserActivity : AppCompatActivity() {

    private lateinit var searchUserInput: EditText
    private lateinit var backBtn: ImageButton
    private lateinit var searchBtn: ImageButton
    private lateinit var recycler: RecyclerView

    private var searchUserAdapter: UserAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search_user)

        // Init views
        searchUserInput = findViewById(R.id.saarchUser_View)
        backBtn = findViewById(R.id.back_btn)
        searchBtn = findViewById(R.id.searchUser_btn)
        recycler = findViewById(R.id.searchUser_recycler)

        searchUserInput.requestFocus()

        backBtn.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        searchBtn.setOnClickListener {
            val searchedTerm = searchUserInput.text.toString().trim()
            if (searchedTerm.length < 3) {
                searchUserInput.error = "Enter at least 3 characters"
                return@setOnClickListener
            }
            setupSearchRecyclerView(searchedTerm)
        }
    }

    private fun setupSearchRecyclerView(searchTerm: String) {
        val query = allUserCollectionRefrence()
            .orderBy("name")
            .startAt(searchTerm)
            .endAt(searchTerm + '\uf8ff')

        val options = FirestoreRecyclerOptions.Builder<User>()
            .setQuery(query, User::class.java)
            .build()

        searchUserAdapter = UserAdapter(options, this)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = searchUserAdapter
        searchUserAdapter?.startListening()
    }

    override fun onStart() {
        super.onStart()
        searchUserAdapter?.startListening()
    }

    override fun onStop() {
        super.onStop()
        searchUserAdapter?.stopListening()
    }

    override fun onResume() {
        super.onResume()
        searchUserAdapter?.startListening()
    }
}
