package br.edu.ifsuldeminas.mch.calc;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import de.congrace.exp4j.Calculable;
import de.congrace.exp4j.ExpressionBuilder;
import br.edu.ifsuldeminas.mch.calc.R;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ifsuldeminas.mch.calc";

    // TextViews
    private TextView textViewResultado;
    private TextView textViewUltimaExpressao;

    // Botões numéricos
    private Button buttonZeroID, buttonUmID, buttonDoisID, buttonTresID;
    private Button buttonQuatroID, buttonCincoID, buttonSeisID;
    private Button buttonSeteID, buttonOitoID, buttonNoveID;

    // Botões de operação
    private Button buttonSomaID, buttonSubtracaoID, buttonMultiplicacaoID, buttonDivisaoID;
    private Button buttonPorcentoID, buttonResetID, buttonDeleteID, buttonIgualID;
    private Button buttonVirgulaID;

    // Estado da calculadora
    private String currentExpression = "";
    private double lastResult = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initListeners();
    }

    // Liga os atributos Java aos IDs do XML
    private void initViews() {
        textViewResultado       = findViewById(R.id.textViewResultadoID);
        textViewUltimaExpressao = findViewById(R.id.textViewUltimaExpressaoID);

        buttonZeroID  = findViewById(R.id.buttonZeroID);
        buttonUmID    = findViewById(R.id.buttonUmID);
        buttonDoisID  = findViewById(R.id.buttonDoisID);
        buttonTresID  = findViewById(R.id.buttonTresID);
        buttonQuatroID = findViewById(R.id.buttonQuatroID);
        buttonCincoID  = findViewById(R.id.buttonCincoID);
        buttonSeisID   = findViewById(R.id.buttonSeisID);
        buttonSeteID   = findViewById(R.id.buttonSeteID);
        buttonOitoID   = findViewById(R.id.buttonOitoID);
        buttonNoveID   = findViewById(R.id.buttonNoveID);

        buttonVirgulaID = findViewById(R.id.buttonVirgulaID);

        buttonSomaID           = findViewById(R.id.buttonSomaID);
        buttonSubtracaoID      = findViewById(R.id.buttonSubtracaoID);
        buttonMultiplicacaoID  = findViewById(R.id.buttonMultiplicacaoID);
        buttonDivisaoID        = findViewById(R.id.buttonDivisaoID);
        buttonPorcentoID       = findViewById(R.id.buttonPorcentoID);
        buttonResetID          = findViewById(R.id.buttonResetID);
        buttonDeleteID         = findViewById(R.id.buttonDeleteID);
        buttonIgualID          = findViewById(R.id.buttonIgualID);
    }

    // Define o comportamento dos botões
    private void initListeners() {

        // Listener para números e vírgula
        View.OnClickListener numberClickListener = v -> {
            Button b = (Button) v;
            currentExpression += b.getText().toString();
            textViewUltimaExpressao.setText(currentExpression);
        };

        buttonZeroID.setOnClickListener(numberClickListener);
        buttonUmID.setOnClickListener(numberClickListener);
        buttonDoisID.setOnClickListener(numberClickListener);
        buttonTresID.setOnClickListener(numberClickListener);
        buttonQuatroID.setOnClickListener(numberClickListener);
        buttonCincoID.setOnClickListener(numberClickListener);
        buttonSeisID.setOnClickListener(numberClickListener);
        buttonSeteID.setOnClickListener(numberClickListener);
        buttonOitoID.setOnClickListener(numberClickListener);
        buttonNoveID.setOnClickListener(numberClickListener);
        buttonVirgulaID.setOnClickListener(numberClickListener);

        // Listener para operadores + - * ÷
        View.OnClickListener operatorClickListener = v -> {
         if(currentExpression.isEmpty()){
             // operação não começa com um operador
             return;
         }
         //pega o último caractere digitado
            char lastChar = currentExpression.charAt(currentExpression.length() - 1);

         //se o último já for um operador, n adicona outro
            if(lastChar =='+'||lastChar == '-' || lastChar == '*' || lastChar =='/'){
                return;
            }

            Button b = (Button) v;
            currentExpression += b.getText().toString();
            textViewUltimaExpressao.setText(currentExpression);
        };

        buttonSomaID.setOnClickListener(operatorClickListener);
        buttonSubtracaoID.setOnClickListener(operatorClickListener);
        buttonMultiplicacaoID.setOnClickListener(operatorClickListener);
        buttonDivisaoID.setOnClickListener(operatorClickListener);

        // Botão C (reset)
        buttonResetID.setOnClickListener(v -> {
            currentExpression = "";
            lastResult = 0.0;
            textViewUltimaExpressao.setText("");
            textViewResultado.setText("0");
        });

        // Botão D (delete último caractere)
        buttonDeleteID.setOnClickListener(v -> {
            if (!currentExpression.isEmpty()) {
                currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
                textViewUltimaExpressao.setText(currentExpression);
            }
        });

        // Botão %
        buttonPorcentoID.setOnClickListener(v -> {
            if(currentExpression.isEmpty()){
                return;
            }
            //Encontrando o ultimo "bloco" numérico da expressão
            int i = currentExpression.length() -1;

            //percorre até achar um operador ou o começo da string
            while (i >= 0 &&
                    (Character.isDigit(currentExpression.charAt(i)) ||
                            currentExpression.charAt(i) == ',' ||
                            currentExpression.charAt(i) == '.')) {
                i--;
            }
            //i está em um operador ou -1, então o numero começa em i+1
            int startIndex = i+1;
            String numeroStr = currentExpression.substring(startIndex);

            if (numeroStr.isEmpty()) {
                return;
            }

            // Trocar vírgula por ponto para parsear
            String numeroComPonto = numeroStr.replace(",", ".");

            try {
                double valor = Double.parseDouble(numeroComPonto);
                double valorPercentual = valor / 100.0;

                // Montar de volta a expressão:
                // parte antes do número + novo valor em string
                String antes = currentExpression.substring(0, startIndex);
                String novoNumero = String.valueOf(valorPercentual);

                currentExpression = antes + novoNumero;
                textViewUltimaExpressao.setText(currentExpression);

            } catch (NumberFormatException e) {
                // Se não conseguir converter, não faz nada ou mostra erro simples
                textViewResultado.setText("Erro");
            }

        });

        // Botão =
        buttonIgualID.setOnClickListener(v -> {

            // 1) montar a expressão para o exp4j
            if(currentExpression.isEmpty()){
                return; // nada para calcular.
            }
            // 2) Preciso pegar a expressão digitada
            String expr= currentExpression;
            // 3) Ajustar o formato ( quero ponto em vez de virgula)
            expr = expr.replace(",", ".");
            expr = expr.replace("÷", "/");
            Log.d("CALC_DEBUG", "Expressão enviada: " + expr);

            try{
                //4. Usando o exp4j para fazer a avaliação

                Calculable avaliador = new ExpressionBuilder(expr).build();
                double resultado = avaliador.calculate();

                //5. mostrar o resultado e guardar ele tbm

                textViewResultado.setText(String.valueOf(resultado));

                lastResult = resultado;

                currentExpression = String.valueOf(resultado);
                textViewUltimaExpressao.setText(currentExpression);
                //mantenho a expressão na tela
                textViewUltimaExpressao.setText(currentExpression);
            }catch(Exception e){
                //Caso a expressão for invalida
                textViewResultado.setText("Erro");
            }
        });
    }
}