package hsksfbbf.xbdjkd.dnnd

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {

    data class Item(var name: String, var price: Double, var qty: Int)

    private val items = mutableListOf<Item>()
    private lateinit var listLayout: LinearLayout
    private lateinit var totalText: TextView
    private var search = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadItems()

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(30, 30, 30, 30)

        val title = TextView(this)
        title.text = "🏍️ قطع غيار الموتوسيكلات"
        title.textSize = 24f
        title.gravity = Gravity.CENTER
        root.addView(title)

        totalText = TextView(this)
        totalText.textSize = 18f
        totalText.gravity = Gravity.CENTER
        root.addView(totalText)

        val nameInput = EditText(this)
        nameInput.hint = "اسم القطعة، مثال: تيل فرامل"
        root.addView(nameInput)

        val priceInput = EditText(this)
        priceInput.hint = "السعر بالجنيه"
        priceInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        root.addView(priceInput)

        val qtyInput = EditText(this)
        qtyInput.hint = "الكمية"
        qtyInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        root.addView(qtyInput)

        val addBtn = Button(this)
        addBtn.text = "➕ إضافة البضاعة"
        addBtn.setOnClickListener {
            val name = nameInput.text.toString().trim()
            val price = priceInput.text.toString().toDoubleOrNull()
            val qty = qtyInput.text.toString().toIntOrNull()

            if (name.isEmpty() || price == null || qty == null) {
                Toast.makeText(this, "املى الاسم والسعر والكمية", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            items.add(Item(name, price, qty))
            saveItems()
            showItems()

            nameInput.text.clear()
            priceInput.text.clear()
            qtyInput.text.clear()
            Toast.makeText(this, "اتضافت ✅", Toast.LENGTH_SHORT).show()
        }
        root.addView(addBtn)

        val searchInput = EditText(this)
        searchInput.hint = "🔍 دور على قطعة..."
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                search = s.toString()
                showItems()
            }
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
        })
        root.addView(searchInput)

        val scroll = ScrollView(this)
        listLayout = LinearLayout(this)
        listLayout.orientation = LinearLayout.VERTICAL
        scroll.addView(listLayout)
        root.addView(scroll)

        setContentView(root)
        showItems()
    }

    private fun showItems() {
        listLayout.removeAllViews()

        val totalMoney = items.sumOf { it.price * it.qty }
        val totalQty = items.sumOf { it.qty }
        totalText.text = "أنواع البضاعة: ${items.size} | كل القطع: $totalQty\nقيمة البضاعة: $totalMoney جنيه"

        val shown = items.filter { it.name.contains(search, ignoreCase = true) }

        if (shown.isEmpty()) {
            val empty = TextView(this)
            empty.text = "\nمفيش بضاعة لسه"
            empty.textSize = 18f
            empty.gravity = Gravity.CENTER
            listLayout.addView(empty)
            return
        }

        for (item in shown) {
            val box = LinearLayout(this)
            box.orientation = LinearLayout.VERTICAL
            box.setPadding(20, 20, 20, 20)
            box.setBackgroundColor(Color.parseColor("#FFF3E0"))

            val info = TextView(this)
            val warning = if (item.qty <= 2) "  ⚠️ قربت تخلص" else ""
            info.text = "${item.name}\nالسعر: ${item.price} جنيه\nالكمية: ${item.qty}$warning\nالإجمالي: ${item.price * item.qty} جنيه"
            info.textSize = 18f
            box.addView(info)

            val buttons = LinearLayout(this)
            buttons.orientation = LinearLayout.HORIZONTAL

            val sellBtn = Button(this)
            sellBtn.text = "بيع قطعة"
            sellBtn.setOnClickListener {
                if (item.qty <= 0) {
                    Toast.makeText(this, "القطعة دي خلصت", Toast.LENGTH_SHORT).show()
                } else {
                    item.qty--
                    saveItems()
                    showItems()
                    Toast.makeText(this, "اتباعت قطعة من ${item.name}", Toast.LENGTH_SHORT).show()
                }
            }
            buttons.addView(sellBtn)

            val editBtn = Button(this)
            editBtn.text = "تعديل"
            editBtn.setOnClickListener { editItem(item) }
            buttons.addView(editBtn)

            val delBtn = Button(this)
            delBtn.text = "حذف"
            delBtn.setOnClickListener {
                AlertDialog.Builder(this)
                    .setTitle("حذف القطعة؟")
                    .setMessage("هتحذف ${item.name} خالص")
                    .setPositiveButton("احذف") { _, _ ->
                        items.remove(item)
                        saveItems()
                        showItems()
                    }
                    .setNegativeButton("لأ", null)
                    .show()
            }
            buttons.addView(delBtn)

            box.addView(buttons)

            val space = TextView(this)
            space.text = ""
            listLayout.addView(box)
            listLayout.addView(space)
        }
    }

    private fun editItem(item: Item) {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 20, 40, 20)

        val nameInput = EditText(this)
        nameInput.setText(item.name)
        nameInput.hint = "اسم القطعة"
        layout.addView(nameInput)

        val priceInput = EditText(this)
        priceInput.setText(item.price.toString())
        priceInput.hint = "السعر"
        priceInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        layout.addView(priceInput)

        val qtyInput = EditText(this)
        qtyInput.setText(item.qty.toString())
        qtyInput.hint = "الكمية"
        qtyInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        layout.addView(qtyInput)

        AlertDialog.Builder(this)
            .setTitle("تعديل قطعة")
            .setView(layout)
            .setPositiveButton("حفظ") { _, _ ->
                val price = priceInput.text.toString().toDoubleOrNull()
                val qty = qtyInput.text.toString().toIntOrNull()
                if (nameInput.text.isNotEmpty() && price != null && qty != null) {
                    item.name = nameInput.text.toString()
                    item.price = price
                    item.qty = qty
                    saveItems()
                    showItems()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun saveItems() {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("name", item.name)
            obj.put("price", item.price)
            obj.put("qty", item.qty)
            arr.put(obj)
        }
        getSharedPreferences("parts", Context.MODE_PRIVATE)
            .edit()
            .putString("items", arr.toString())
            .apply()
    }

    private fun loadItems() {
        val data = getSharedPreferences("parts", Context.MODE_PRIVATE)
            .getString("items", null) ?: return
        val arr = JSONArray(data)
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            items.add(
                Item(
                    obj.getString("name"),
                    obj.getDouble("price"),
                    obj.getInt("qty")
                )
            )
        }
    }
}