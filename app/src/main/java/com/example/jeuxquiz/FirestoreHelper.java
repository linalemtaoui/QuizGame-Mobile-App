package com.example.jeuxquiz;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class FirestoreHelper {

    private static final String COLLECTION_QUESTIONS = "questions";

    public interface OnQuestionsFetchedListener {
        void onSuccess(List<QuestionModel> questions);
        void onFailure(Exception e);
    }

    public interface OnOperationCompleteListener {
        void onSuccess();
        void onFailure(Exception e);
    }

    private static FirebaseFirestore getDb() {
        return FirebaseFirestore.getInstance();
    }

    public static void getQuestionsByCategory(String category, OnQuestionsFetchedListener listener) {
        getDb().collection(COLLECTION_QUESTIONS)
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener((QuerySnapshot queryDocumentSnapshots) -> {
                    List<QuestionModel> list = new ArrayList<>();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        QuestionModel model = doc.toObject(QuestionModel.class);
                        if (model != null) {
                            model.setDocumentId(doc.getId());
                            list.add(model);
                        }
                    }
                    listener.onSuccess(list);
                })
                .addOnFailureListener(listener::onFailure);
    }

    public static void addQuestion(QuestionModel question, OnOperationCompleteListener listener) {
        getDb().collection(COLLECTION_QUESTIONS)
                .add(question)
                .addOnSuccessListener(documentReference -> {
                    question.setDocumentId(documentReference.getId());
                    listener.onSuccess();
                })
                .addOnFailureListener(listener::onFailure);
    }

    public static void updateQuestion(QuestionModel question, OnOperationCompleteListener listener) {
        if (question.getDocumentId() == null || question.getDocumentId().isEmpty()) {
            listener.onFailure(new IllegalArgumentException("Document ID is null or empty"));
            return;
        }
        getDb().collection(COLLECTION_QUESTIONS)
                .document(question.getDocumentId())
                .set(question)
                .addOnSuccessListener(aVoid -> listener.onSuccess())
                .addOnFailureListener(listener::onFailure);
    }

    public static void deleteQuestion(String documentId, OnOperationCompleteListener listener) {
        if (documentId == null || documentId.isEmpty()) {
            listener.onFailure(new IllegalArgumentException("Document ID is null or empty"));
            return;
        }
        getDb().collection(COLLECTION_QUESTIONS)
                .document(documentId)
                .delete()
                .addOnSuccessListener(aVoid -> listener.onSuccess())
                .addOnFailureListener(listener::onFailure);
    }
}
