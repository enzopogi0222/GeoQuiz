package com.example.geoquiz;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private Button mTrueButton;
    private Button mFalseButton;
    private Button mCheatButton;
    private ImageButton mNextButton;

    private ImageButton mPrevButton;
    private TextView mQuestionTextView;
    private TextView mCheatTokensTextView;
    private Question[] mQuestionBank = new Question[]{
            new Question(R.string.question_australia, true),
            new Question(R.string.question_oceans, true),
            new Question(R.string.question_mideast, false),
            new Question(R.string.question_africa, false),
            new Question(R.string.question_americas, true),
            new Question(R.string.question_asia, true),
    };
    private int mCurrentIndex = 0;
    private static final String TAG = "QuizActivity";
    private static final String KEY_INDEX = "index";

    private int mCorrectAnswers = 0;
    private int mAnsweredQuestions = 0;
    private boolean mQuizCompleted = false;
    private static final int REQUEST_CODE_CHEAT = 0;
    private static final String KEY_CHEATED = "cheated";
    private static final String KEY_CHEATS_USED = "com.example.geoquiz.cheats_used";
    private int mCheatsUsed = 0;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate(Bundle) called");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        if (savedInstanceState != null) {
            mCurrentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            boolean cheated = savedInstanceState.getBoolean(KEY_CHEATED, false);
            mQuestionBank[mCurrentIndex].setCheatedOn(cheated);
            mCheatsUsed = savedInstanceState.getInt(KEY_CHEATS_USED, 0);
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mQuestionTextView = (TextView) findViewById(R.id.question_text_view);
        mQuestionTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                updateQuestion();
            }
        });

        mCheatTokensTextView = (TextView) findViewById(R.id.cheat_tokens_text_view);


        mTrueButton = (Button) findViewById(R.id.true_button);
        mTrueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(true);
            }
        });

        mFalseButton = (Button) findViewById(R.id.false_button);
        mFalseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(false);
            }
        });

        mPrevButton = (ImageButton) findViewById(R.id.prev_button);
        mPrevButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex - 1 + mQuestionBank.length) % mQuestionBank.length;
                updateQuestion();
            }
        });

        mNextButton = (ImageButton) findViewById(R.id.next_button);
        mNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.length;

                updateQuestion();
            }
        });

        mCheatButton = (Button) findViewById(R.id.cheat_button);
        mCheatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
                Intent intent = CheatActivity.newIntent(MainActivity.this, answerIsTrue);
                startActivityForResult(intent, REQUEST_CODE_CHEAT);
            }
        });
        updateQuestion();
        updateCheatTokens();
    }

    private void updateQuestion() {
        int question = mQuestionBank[mCurrentIndex].getTextResId();
        mQuestionTextView.setText(question);

        boolean currentQuestionAnswered = mQuestionBank[mCurrentIndex].isAnswered();
        if (!mQuizCompleted && !currentQuestionAnswered){
            mTrueButton.setEnabled(true);
            mFalseButton.setEnabled(true);
        } else {
            mTrueButton.setEnabled(false);
            mFalseButton.setEnabled(false);
        }
    }

    private void updateCheatTokens() {
        int cheatsRemaining = 3 - mCheatsUsed;
        mCheatTokensTextView.setText(getString(R.string.cheat_tokens_remaining, cheatsRemaining));
        if (cheatsRemaining <= 0) {
            mCheatButton.setEnabled(false);
        }
    }


    private void checkAnswer (boolean userPressedTrue) {
        mQuestionBank[mCurrentIndex].setAnswered(true);
        updateButtonState();

        boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
        mAnsweredQuestions++;

        int messageResId = 0;
        if (mQuestionBank[mCurrentIndex].hasCheatedOn()) {
            messageResId = R.string.judgement_toast;
        } else {
            if (userPressedTrue == answerIsTrue) {
                messageResId = R.string.correct_toast;
                mCorrectAnswers++;
            } else {
                messageResId = R.string.incorrect_toast;
            }
        }
            Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();

        if (mAnsweredQuestions == mQuestionBank.length) {
            mQuizCompleted = true;
            displayScore();
        }
    }

    private void displayScore() {
        double percentage = ((double) mCorrectAnswers / mQuestionBank.length) * 100;
        String scoreMessage = "Quiz Grade: " + String.format("%.2f", percentage) + "%";
        Toast.makeText(this, scoreMessage, Toast.LENGTH_LONG).show();
    }

    private void updateButtonState(){
        boolean currentQuestionAnswered = mQuestionBank[mCurrentIndex].isAnswered();
        mTrueButton.setEnabled(!currentQuestionAnswered);
        mFalseButton.setEnabled(!currentQuestionAnswered);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != Activity.RESULT_OK) {
            return;
        }
        if (requestCode == REQUEST_CODE_CHEAT) {
            if (data == null) {
                return;
            }
            boolean cheated = CheatActivity.wasAnswerShown(data);
            if (cheated) {
                mQuestionBank[mCurrentIndex].setCheatedOn(true);
                mCheatsUsed++;
                updateCheatTokens();
            }

        }
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() called" );
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() called");
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG,"onPause() called");
    }

    @Override
    protected void onSaveInstanceState(Bundle savedInstanceState){
        super.onSaveInstanceState(savedInstanceState);
        Log.i(TAG, "onSaveInstanceState");
        savedInstanceState.putInt(KEY_INDEX, mCurrentIndex);
        savedInstanceState.putBoolean(KEY_CHEATED, mQuestionBank[mCurrentIndex].hasCheatedOn());
        savedInstanceState.putInt(KEY_CHEATS_USED, mCheatsUsed);
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() called");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() called");
    }
}
