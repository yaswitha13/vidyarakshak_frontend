package com.simats.vidhyarakshak

import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.EditText

object ValidationUtils {

    fun isValidEmail(email: String): Boolean {
        return email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPhoneNumber(phone: String): Boolean {
        val pattern = Regex("^[6-9][0-9]{9}$")
        return pattern.matches(phone)
    }

    fun isValidUsername(username: String): Boolean {
        val pattern = Regex("^[a-zA-Z0-9]{4,}$")
        return username.isNotEmpty() && pattern.matches(username)
    }

    fun isValidRollNo(rollNo: String): Boolean {
        val pattern = Regex("^[a-zA-Z0-9]{1,}$")
        return rollNo.isNotEmpty() && pattern.matches(rollNo)
    }

    fun isValidName(name: String): Boolean {
        val pattern = Regex("^[a-zA-Z\\s]{3,}$")
        return name.isNotEmpty() && pattern.matches(name)
    }

    fun isValidAnnualIncome(income: String): Boolean {
        if (income.isEmpty()) return false
        val clean = income.replace(",", "")
        return clean.toDoubleOrNull() != null && clean.toDouble() >= 0
    }

    fun isValidDistance(distance: String): Boolean {
        if (distance.isEmpty()) return false
        return distance.toDoubleOrNull() != null && distance.toDouble() >= 0
    }

    fun isValidTeacherId(id: String): Boolean {
        val pattern = Regex("^[a-zA-Z0-9]+$")
        return id.isNotEmpty() && pattern.matches(id)
    }

    fun isValidSubject(subj: String): Boolean {
        val pattern = Regex("^[a-zA-Z\\s]+$")
        return subj.isNotEmpty() && pattern.matches(subj)
    }

    fun attachRealTimeValidation(editText: EditText, validationType: String, onValidationResult: (Boolean) -> Unit) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val input = s?.toString()?.trim() ?: ""
                val isValid = when (validationType) {
                    "email" -> if (input.isEmpty()) true else isValidEmail(input)
                    "phone" -> isValidPhoneNumber(input)
                    "username" -> isValidUsername(input)
                    "roll_no" -> isValidRollNo(input)
                    "name" -> isValidName(input)
                    "income" -> isValidAnnualIncome(input)
                    "distance" -> isValidDistance(input)
                    "teacher_id" -> isValidTeacherId(input)
                    "subject" -> isValidSubject(input)
                    "required" -> input.isNotEmpty()
                    else -> true
                }
                
                onValidationResult(isValid)
            }
        })
    }
}
