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
import com.example.test.calculator.LoanCalculator
import com.example.test.ui.theme.DebtData
import com.example.test.ui.theme.MultipleVariantDebtData
import com.example.test.ui.theme.PeriodData
import com.example.test.ui.theme.TableRowAdapter
import org.w3c.dom.Text


class MonthlyPaymentTab : Fragment() {
    private lateinit var loanDataModel: LoanDataModel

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

        loanDataModel = ViewModelProvider(requireActivity()).get(LoanDataModel::class.java)



        // override text watcher methods for our needs
        val watcher = object: TextWatcher{
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

            }

            override fun afterTextChanged(s: Editable?) {
                if(rate.text.isNotEmpty() && time.text.isNotEmpty() && principal.text.isNotEmpty()){

                    // setup debt data
                    var calc : LoanCalculator = LoanCalculator()
                    var debtData: MultipleVariantDebtData = calc.getDebtData(principal.text.toString().toDouble(), rate.text.toString().toDouble(), time.text.toString().toInt())

                    // Send  debt initial data to the other fragments
                    loanDataModel.loanParameters.value  = debtData

                    val monthlyPayText = view.findViewById<TextView>(R.id.MonthlyPayment)
                    val effectiveRatText = view.findViewById<TextView>(R.id.efectiveRate)
                    "%.2f".format(debtData.givenDebtData.monthlyPayment).also { monthlyPayText.text = it }
                    "%.3f".format(debtData.givenDebtData.effectiveInterestRate).also { effectiveRatText.text = it }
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
}

class PaymentsTableTab : Fragment() {

    private lateinit var tableRecyclerView : RecyclerView
    private var payments_list =  ArrayList<PeriodData>()
    private lateinit var tableRowAdapter: TableRowAdapter

    private lateinit var loanDataModel: LoanDataModel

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

        loanDataModel = ViewModelProvider(requireActivity()).get(LoanDataModel::class.java)
        // Observe the message that passes initial debt parameters
        loanDataModel.loanParameters.observe(viewLifecycleOwner) { debtData ->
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

            for (item in debtData.givenDebtData.loanRepaymentTable) {
                tempTextView.text = "%d".format(item.month)
                tempTextView.measure(
                    View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED
                )
                maxMonthWidth = maxOf(maxMonthWidth, tempTextView.measuredWidth)
            }

            for(item in debtData.givenDebtData.loanRepaymentTable){
                // take interest width
                "%.2f".format(item.monthlyInterest).also { tempTextView.text = it }
                tempTextView.measure(
                    View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED
                )
                maxInterestWidth = maxOf(maxInterestWidth, tempTextView.measuredWidth)
            }

            for(item in debtData.givenDebtData.loanRepaymentTable){
                // take interest width
                "%.2f".format(item.monthlyPrincipal).also { tempTextView.text = it }
                tempTextView.measure(
                    View.MeasureSpec.UNSPECIFIED,
                    View.MeasureSpec.UNSPECIFIED
                )
                maxPrincipalWidth = maxOf(maxPrincipalWidth, tempTextView.measuredWidth)
            }
            for(item in debtData.givenDebtData.loanRepaymentTable){
                // take interest width
                "%.2f".format(item.balanceAtEndOfMonth).also { tempTextView.text = it }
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
                debtData.givenDebtData.loanRepaymentTable,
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
}
