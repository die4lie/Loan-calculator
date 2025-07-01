package com.example.test
import android.content.Context
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.test.ui.theme.DebtInitialData
import com.example.test.ui.theme.LoanParameters
import com.example.test.ui.theme.TableRowAdapter
import org.w3c.dom.Text


class MonthlyPaymentTab : Fragment() {
    private lateinit var loanDataModel: InitialLoanDataModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.monthly_payment_tab, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rate =   view.findViewById<TextView>(R.id.interestRate)
        val time = view.findViewById<TextView>(R.id.time)
        val principal = view.findViewById<TextView>(R.id.principal)
        val ear = view.findViewById<TextView>(R.id.efectiveRate)
        val io = view.findViewById<View>(R.id.main)

        loanDataModel = ViewModelProvider(requireActivity()).get(InitialLoanDataModel::class.java)



        // override text watcher methods for our needs
        val watcher = object: TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                if(rate.text.isNotEmpty() && time.text.isNotEmpty() && principal.text.isNotEmpty()){
                    Log.d("rate got and other are not empty!--->", rate.text.toString())
                    calculateAndShow(io, principal.text.toString().toDouble(), rate.text.toString().toDouble(), time.text.toString().toInt())

                    // Send  debnt initial data to the other fragment
                    loanDataModel.loanParameters.value = DebtInitialData(
                        principal.text.toString().toDouble(),
                        rate.text.toString().toDouble(),
                        time.text.toString().toInt()
                    )
                }
            }
        }


        rate.addTextChangedListener(watcher)
        time.addTextChangedListener(watcher)
        principal.addTextChangedListener(watcher)

        view.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                val focusedView = requireActivity().currentFocus
                if (focusedView is EditText) {
                    val outRect = Rect()
                    focusedView.getGlobalVisibleRect(outRect)
                    if (!outRect.contains(event.rawX.toInt(), event.rawY.toInt())) {
                        focusedView.clearFocus()
                        hideKeyboard()
                    }
                }
            }
            false
        }




    }



    private fun Fragment.hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        view?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
    }

    private fun calculateAndShow(view: View, principal: Double, interestRate: Double, years: Int) {
        val monthlyRate = interestRate / 12 / 100
        val months = years * 12
        Log.d("interest rate:", interestRate.toString())
        val emi = if (monthlyRate != 0.0) {
            (principal * monthlyRate * Math.pow(1.00 + monthlyRate.toDouble(), months.toDouble())) /
                    (Math.pow(1 + monthlyRate, months.toDouble()) - 1)
        } else {
            principal / months
        }
        val efectiveRate = (Math.pow((1+(interestRate/100)/12), 12.00) -1)*100

        val filtered_monthly_payment: String = "%.2f".format(emi)
        val filtered_ear: String = "%.2f".format(efectiveRate)

        val monthly_pay_text = view.findViewById<TextView>(R.id.MonthlyPayment)
        val ear_text = view.findViewById<TextView>(R.id.efectiveRate)

        monthly_pay_text.text = filtered_monthly_payment.toString()
        ear_text.text = filtered_ear.toString()
    }

}

class PaymentsTableTab : Fragment() {

    private lateinit var tableRecyclerView : RecyclerView
    private var payments_list = ArrayList<LoanParameters>()
    private lateinit var tableRowAdapter: TableRowAdapter
    private lateinit var user : LoanParameters

    private lateinit var loanDataModel: InitialLoanDataModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.payments_table_tab, container, false)
    }

    @RequiresApi(Build.VERSION_CODES.P)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loanDataModel = ViewModelProvider(requireActivity()).get(InitialLoanDataModel::class.java)
        // Observe the message that passes initial debt parameters
        loanDataModel.loanParameters.observe(viewLifecycleOwner) { msg ->
            //return@observe msg
            payments_list = getMonthlyPaymentsList(msg.principal, msg.interestRate, msg.timeInYears)
            tableRecyclerView = view.findViewById(R.id.table_recycler_view)

            var maxMonthWidth = 0
            var maxInterestWidth = 0
            var maxPrincipalWidth = 0
            var maxBalanceWidth = 0

            // Create one temporary TextView once (do NOT forget to set context)
            val tempTextView = TextView(requireContext()).apply {
                textSize = 16.0f
                typeface = Typeface.DEFAULT_BOLD  // if applicable
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }

            for (item in payments_list) {
                tempTextView.text = item.month
                tempTextView.measure(
                    View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED
                )
                maxMonthWidth = maxOf(maxMonthWidth, tempTextView.measuredWidth)
            }

            for(item in payments_list){
                // take interest width
                tempTextView.text = item.monthlyInterest
                tempTextView.measure(
                    View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED
                )
                maxInterestWidth = maxOf(maxInterestWidth, tempTextView.measuredWidth)
            }

            for(item in payments_list){
                // take interest width
                tempTextView.text = item.monthlyPrincipal
                tempTextView.measure(
                    View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED
                )
                maxPrincipalWidth = maxOf(maxPrincipalWidth, tempTextView.measuredWidth)
            }
            for(item in payments_list){
                // take interest width
                tempTextView.text = item.balanceAtEndOfMonth
                tempTextView.measure(
                    View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED
                )
                maxBalanceWidth = maxOf(maxBalanceWidth, tempTextView.measuredWidth)
            }


            Log.d("Calculation--->","calc is here!")
            Log.d("maxMonthWidth--->",maxMonthWidth.toString())
            Log.d("maxInterestWidth--->",maxInterestWidth.toString())
            Log.d("maxPrincipalWidth--->",maxPrincipalWidth.toString())
            Log.d("maxBalanceWidth--->",maxBalanceWidth.toString())

            tableRowAdapter = TableRowAdapter(
                payments_list,
                view,
                maxMonthWidth,
                maxInterestWidth,
                maxPrincipalWidth,
                maxBalanceWidth
            )

            tableRecyclerView.layoutManager = LinearLayoutManager(view.context)
            tableRecyclerView.adapter = tableRowAdapter
        }
    }

    private fun getMonthlyPaymentsList(loan: Double, interestRate: Double, years: Int) : ArrayList<LoanParameters>  {
        val monthlyRate = interestRate / 12 / 100
        val months = years * 12
        Log.d("interest rate:", interestRate.toString())
        val emi = if (monthlyRate != 0.0) {
            (loan * monthlyRate * Math.pow(1.00 + monthlyRate.toDouble(), months.toDouble())) /
                    (Math.pow(1 + monthlyRate, months.toDouble()) - 1)
        } else {
            loan / months
        }
        val efectiveRate = (Math.pow((1+(interestRate/100)/12), 12.00) -1)*100

        val payments_list = ArrayList<LoanParameters>()

        var monthlyInterest :Double = loan*monthlyRate
        var monthlyInterest_old :Double = 0.00

        var monthlyPrincipal: Double = emi - monthlyInterest
        var monthlyPrincipal_old: Double = 0.00

        var balanceAtTheEndOfMonth: Double = loan
        var balanceAtTheEndOfMonth_old: Double = loan


        for (i in 0..months) {
            if(i == 0){
                payments_list.add(LoanParameters(
                    "%d".format(i),
                    "%.2f".format(monthlyInterest),
                    "%.2f".format(monthlyPrincipal),
                    "%.2f".format(balanceAtTheEndOfMonth)))
            } else {
                // calculate new ones
                balanceAtTheEndOfMonth = balanceAtTheEndOfMonth_old - monthlyPrincipal_old
                monthlyInterest = balanceAtTheEndOfMonth*monthlyRate
                monthlyPrincipal = emi - monthlyInterest

                payments_list.add(LoanParameters(
                    "%d".format(i),
                    "%.2f".format(monthlyInterest),
                    "%.2f".format(monthlyPrincipal),
                    "%.2f".format(balanceAtTheEndOfMonth)))
            }
            balanceAtTheEndOfMonth_old = balanceAtTheEndOfMonth
            //monthlyInterest_old = monthlyInterest
            monthlyPrincipal_old = monthlyPrincipal

        }
        return  payments_list
    }
}
