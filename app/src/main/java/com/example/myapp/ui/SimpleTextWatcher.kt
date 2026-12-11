package com.example.myapp.ui

import android.text.Editable
import android.text.TextWatcher

class SimpleTextWatcher(private val despuesDeCambiar: (String) -> Unit) : TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        despuesDeCambiar(s?.toString().orEmpty())
    }
    override fun afterTextChanged(s: Editable?) = Unit
}
