package com.carlos.unicalc.utils

import android.content.Context
import android.content.SharedPreferences
import com.carlos.unicalc.data.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("unicalc_session", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUser(user: User) {
        val userJson = gson.toJson(user)
        prefs.edit().apply {
            putBoolean("is_logged_in", true)
            putString("user_data", userJson)
            apply()
        }
    }

    fun saveSession(email: String, name: String) {
        // Método legacy para compatibilidad
        val user = User(name, "", "", 0, email, "")
        saveUser(user)
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun getUser(): User? {
        val userJson = prefs.getString("user_data", null)
        return if (userJson != null) {
            gson.fromJson(userJson, User::class.java)
        } else null
    }

    fun getUserName(): String = getUser()?.nombres ?: "Usuario"
    fun getUserEmail(): String = getUser()?.correo ?: ""
    fun getUserFullName(): String = "${getUser()?.nombres ?: ""} ${getUser()?.apellidos ?: ""}".trim()

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun saveRegisteredUsers(users: List<User>) {
        val usersJson = gson.toJson(users)
        prefs.edit().putString("registered_users", usersJson).apply()
    }

    fun getRegisteredUsers(): List<User> {
        val usersJson = prefs.getString("registered_users", null)
        return if (usersJson != null) {
            val type = object : TypeToken<List<User>>() {}.type
            gson.fromJson(usersJson, type)
        } else emptyList()
    }

    fun registerUser(user: User): Boolean {
        val users = getRegisteredUsers().toMutableList()
        if (users.any { it.correo == user.correo }) {
            return false // Usuario ya existe
        }
        users.add(user)
        saveRegisteredUsers(users)
        return true
    }

    fun loginUser(correo: String, clave: String): Boolean {
        val users = getRegisteredUsers()
        val user = users.find { it.correo == correo && it.clave == clave }
        if (user != null) {
            saveUser(user)
            return true
        }
        return false
    }
}
