package com.evaluacion.condominios

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import org.json.JSONObject

class UserManagementActivity : AppCompatActivity() {

    private val TAG = "UserManagementActivity"
    private lateinit var listView: ListView
    private lateinit var progress: ProgressBar
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var fabAddUser: FloatingActionButton

    private val userList = ArrayList<User>()
    private val userDisplayList = ArrayList<String>()
    private var departmentId: Int = -1

    // Simple data class to hold user info
    data class User(val id: Int, val name: String, val email: String, val role: String, val status: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        departmentId = intent.getIntExtra("department_id", -1)
        if (departmentId == -1) {
            Toast.makeText(this, "Error: ID de departamento no encontrado", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        listView = findViewById(R.id.listUsers)
        progress = findViewById(R.id.progress)
        fabAddUser = findViewById(R.id.fabAddUser)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, userDisplayList)
        listView.adapter = adapter

        fabAddUser.setOnClickListener {
            val intent = Intent(this, CreateUserActivity::class.java)
            intent.putExtra("department_id", departmentId)
            startActivity(intent)
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            showUserOptions(userList[position])
        }
    }

    override fun onResume() {
        super.onResume()
        loadUsers()
    }

    private fun loadUsers() {
        progress.visibility = View.VISIBLE
        // Asumimos que existirá un endpoint en ApiClient para obtener usuarios por departamento
        ApiClient.getUsersByDepartment(departmentId, object : ApiClient.Callback {
            override fun onSuccess(res: JSONObject) {
                runOnUiThread {
                    progress.visibility = View.GONE
                    userList.clear()
                    userDisplayList.clear()
                    val users = res.getJSONArray("users")
                    for (i in 0 until users.length()) {
                        val userObj = users.getJSONObject(i)
                        val user = User(
                            id = userObj.getInt("id_usuario"),
                            name = userObj.getString("nombre"),
                            email = userObj.getString("email"),
                            role = userObj.getString("rol"),
                            status = userObj.getString("estado")
                        )
                        userList.add(user)
                        userDisplayList.add("${user.name} (${user.email}) - ${user.status}")
                    }
                    adapter.notifyDataSetChanged()
                }
            }

            override fun onError(message: String) {
                runOnUiThread {
                    progress.visibility = View.GONE
                    Log.e(TAG, "Error loading users: $message")
                    Toast.makeText(this@UserManagementActivity, "Error al cargar usuarios: $message", Toast.LENGTH_LONG).show()
                }
            }
        })
    }

    private fun showUserOptions(user: User) {
        val options = arrayOf("Cambiar Estado", "Eliminar Usuario")

        AlertDialog.Builder(this)
            .setTitle(user.name)
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> showStatusDialog(user)
                    1 -> showDeleteConfirmation(user)
                }
            }
            .show()
    }

    private fun showStatusDialog(user: User) {
        val newStatus = if (user.status == "ACTIVO") "INACTIVO" else "ACTIVO"
        AlertDialog.Builder(this)
            .setTitle("Cambiar Estado")
            .setMessage("¿Desea cambiar el estado de ${user.name} a $newStatus?")
            .setPositiveButton("Sí") { _, _ ->
                // Asumimos un endpoint para actualizar estado de usuario
                ApiClient.updateUserStatus(user.id, newStatus, object: ApiClient.Callback {
                    override fun onSuccess(res: JSONObject) { runOnUiThread { loadUsers() } }
                    override fun onError(message: String) {
                        runOnUiThread { Toast.makeText(this@UserManagementActivity, "Error: $message", Toast.LENGTH_SHORT).show() }
                    }
                })
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun showDeleteConfirmation(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Usuario")
            .setMessage("¿Está seguro de que desea eliminar a ${user.name}? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                // Asumimos un endpoint para eliminar usuario
                ApiClient.deleteUser(user.id, object: ApiClient.Callback {
                    override fun onSuccess(res: JSONObject) { runOnUiThread { loadUsers() } }
                    override fun onError(message: String) {
                        runOnUiThread { Toast.makeText(this@UserManagementActivity, "Error: $message", Toast.LENGTH_SHORT).show() }
                    }
                })
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}