package com.example.talknest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.utils.FirebaseUtil.allChatroomCollectionRefrence
import com.example.talknest.utils.FirebaseUtil.currentUserId
import com.firebase.ui.firestore.FirestoreRecyclerOptions
import com.google.firebase.firestore.Query

class ChatFragment : Fragment() {
    var recyclerView: RecyclerView? = null

    var adapter: RecenetChatRecyclerAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_chat, container, false)
        recyclerView = view.findViewById(R.id.recyclerview)
        setupRecyclerView()
        return view
    }


    fun setupRecyclerView() {
        val query = allChatroomCollectionRefrence()
            .whereArrayContains("userIds", currentUserId()!!)
            .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)


        //.whereGreaterThanOrEqualTo("Name" , SearchedUser);
        val options = FirestoreRecyclerOptions.Builder<ChatRoomModel>()
            .setQuery(query, ChatRoomModel::class.java)
            .build()

        adapter = RecenetChatRecyclerAdapter(options, context)
        recyclerView!!.layoutManager = LinearLayoutManager(context)
        recyclerView!!.adapter = adapter
        adapter!!.startListening()
    }


    override fun onStart() {
        super.onStart()
        if (adapter != null) {
            adapter!!.startListening()
        }
    }

    override fun onStop() {
        super.onStop()
        if (adapter != null) {
            adapter!!.stopListening()
        }
    }

    override fun onResume() {
        super.onResume()

        if (adapter != null) {
            adapter!!.notifyDataSetChanged()
        }
    }
}