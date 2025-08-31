package com.example.talknest

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.talknest.utils.FirebaseUtil.currentUserDetails
import com.google.android.gms.tasks.Task
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationBarView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private var recyclerView: RecyclerView? = null
    private var firestore: FirebaseFirestore? = null
    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var searchbtn: ImageButton
    private lateinit var moreVertBtn: ImageButton

    private lateinit var chatFragment: Fragment
    private lateinit var groupFragment: Fragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        chatFragment = ChatFragment()
        groupFragment = GroupFragment()

        bottomNavigationView = findViewById(R.id.bottom_nav_view)
        searchbtn = findViewById(R.id.search_btn)
        moreVertBtn = findViewById(R.id.more_options)

        moreVertBtn.setOnClickListener { v ->
            val popup = PopupMenu(this@MainActivity, v)
            popup.menuInflater.inflate(R.menu.my_menu, popup.menu)

            popup.setOnMenuItemClickListener { item: MenuItem ->
                when (item.itemId) {
                    R.id.profile -> {
                        startActivity(Intent(this@MainActivity, ProfileActivity::class.java))
                        true
                    }
                    R.id.settings -> {
                        Toast.makeText(this@MainActivity, "Clicked Settings", Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.group -> {
                        startActivity(Intent(this@MainActivity, CreateGroupActivity::class.java))
                        Toast.makeText(this@MainActivity, "Clicked Groups", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        searchbtn.setOnClickListener {
            startActivity(Intent(this@MainActivity, SearchUserActivity::class.java))
        }

        bottomNavigationView.setOnItemSelectedListener(NavigationBarView.OnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.menu_chat -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frame_layout, chatFragment).commit()
                }
                R.id.menu_group -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frame_layout, groupFragment).commit()
                }
            }
            true
        })
        bottomNavigationView.selectedItemId = R.id.menu_chat

        fCMToken
    }

    private val fCMToken: Unit
        get() {
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task: Task<String?> ->
                if (task.isSuccessful) {
                    val token = task.result
                    currentUserDetails().update("fcmToken", token)
                }
            }
        }
}
