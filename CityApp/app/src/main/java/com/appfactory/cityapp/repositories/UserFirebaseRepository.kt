package com.appfactory.cityapp.repositories

import android.util.Log
import com.appfactory.cityapp.models.User
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object UserFirebaseRepository {
    private val db =
        FirebaseDatabase.getInstance("https://cityapp-7da02-default-rtdb.firebaseio.com/")
            .getReference("users")

    //Module standard (pasii) de create a unei noi intrari in
    //Firebase
    fun addUser(user: User, id: String) {
        db.child(id).setValue(user.copy(id = id))
    }

    fun getUserPhoneById(uid: String, callback: (String?) -> Unit) {
        db.child(uid).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val user = snapshot.getValue(User::class.java)
                    callback(user?.phone)
                } else {
                    callback(null)
                }
            }
            .addOnFailureListener {
                callback(null)
            }
    }

    fun getUserById(uid: String, callback: (User?) -> Unit) {
        db.child(uid).get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(User::class.java)
                callback(user)
            }
            .addOnFailureListener { error ->
                Log.e("Firebase", "Failed to get user: ${error.message}")
                callback(null)
            }
    }

    fun updateUser(user: User){
        db.child(user.id).setValue(user)
    }

//    fun updateQuote(quote: Quote){
//        db.child(quote.id).setValue(quote)
//    }
//
//    fun deleteQuote(id: String){
//        db.child(id).removeValue()
//    }
//
//    fun getQuotes(onDataChange: (List<Quote>) -> Unit) {
//        db.addValueEventListener(object : ValueEventListener {
//            override fun onDataChange(snapshot: DataSnapshot) {
//                val quoteList = mutableListOf<Quote>()
//                snapshot.children.forEach {
//                    val quote = it.getValue(Quote::class.java)
//                        ?.let { quote -> quoteList.add(quote) }
//                }
//                onDataChange(quoteList)
//            }
//
//            override fun onCancelled(error: DatabaseError) {
//            }
//
//        })
//    }
}