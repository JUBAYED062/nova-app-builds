package com.novaapp.mhfdgiidb

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class ProductActivity : AppCompatActivity() {

    private lateinit var btnAddProduct: Button
    private lateinit var listProducts: ListView
    private lateinit var sharedPreferences: SharedPreferences
    private val productList = mutableListOf<Product>()
    private lateinit var adapter: ProductAdapter

    data class Product(val name: String, val description: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product)

        btnAddProduct = findViewById(R.id.btnAddProduct)
        listProducts = findViewById(R.id.listProducts)
        sharedPreferences = getSharedPreferences("products_pref", Context.MODE_PRIVATE)

        loadProducts()

        adapter = ProductAdapter(this, productList)
        listProducts.adapter = adapter

        btnAddProduct.setOnClickListener {
            showAddProductDialog()
        }
    }

    private fun loadProducts() {
        productList.clear()
        val jsonString = sharedPreferences.getString("products_list", "[]") ?: "[]"
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            productList.add(Product(obj.getString("name"), obj.getString("desc")))
        }
    }

    private fun saveProducts() {
        val jsonArray = JSONArray()
        for (p in productList) {
            val obj = JSONObject().apply {
                put("name", p.name)
                put("desc", p.description)
            }
            jsonArray.put(obj)
        }
        sharedPreferences.edit().putString("products_list", jsonArray.toString()).apply()
    }

    private fun showAddProductDialog() {
        val builder = AlertDialog.Builder(this)
        val inflater = layoutInflater
        val dialogView = inflater.inflate(R.layout.item_chat_message, null) // Simple reuse or container view
        
        // Let's build a clean layout programmatically or simple views for the dialog
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 30, 40, 10)
        }

        val etName = EditText(this).apply {
            hint = getString(R.string.product_name_hint)
        }
        val etDesc = EditText(this).apply {
            hint = getString(R.string.product_desc_hint)
        }

        layout.addView(etName)
        layout.addView(etDesc)

        builder.setTitle(getString(R.string.dialog_add_product_title))
            .setView(layout)
            .setPositiveButton(getString(R.string.ok)) { _, _ ->
                val name = etName.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                if (name.isNotEmpty()) {
                    productList.add(Product(name, desc))
                    saveProducts()
                    adapter.notifyDataSetChanged()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    class ProductAdapter(context: Context, private val items: List<Product>) :
        ArrayAdapter<Product>(context, R.layout.item_product, items) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_product, parent, false)
            val product = items[position]

            val tvName = view.findViewById<TextView>(R.id.tvProductName)
            val tvDesc = view.findViewById<TextView>(R.id.tvProductDesc)

            tvName.text = product.name
            tvDesc.text = product.description

            return view
        }
    }
}