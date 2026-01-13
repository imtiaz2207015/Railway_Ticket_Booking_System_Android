package com.example.railwaymanagementapp.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.railwaymanagementapp.data.model.Train;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class TrainRepository {
    private final FirebaseFirestore db;
    private final CollectionReference trainsRef;

    public TrainRepository() {
        db = FirebaseFirestore.getInstance();
        trainsRef = db.collection("trains");
    }

    public Task<Void> saveTrain(Train train) {
        return trainsRef.document(train.getTrainId()).set(train);
    }

    public Task<QuerySnapshot> getAllTrains() {
        return trainsRef.get();
    }

    public Task<Void> deleteTrain(String trainId) {
        return trainsRef.document(trainId).delete();
    }

    public LiveData<List<Train>> getTrainsLiveData() {
        MutableLiveData<List<Train>> trainsLiveData = new MutableLiveData<>();
        
        trainsRef.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                trainsLiveData.setValue(new ArrayList<>());
                return;
            }
            
            if (snapshot != null) {
                List<Train> trains = new ArrayList<>();
                snapshot.getDocuments().forEach(doc -> {
                    Train train = doc.toObject(Train.class);
                    if (train != null) {
                        train.setTrainId(doc.getId());
                        trains.add(train);
                    }
                });
                trainsLiveData.setValue(trains);
            }
        });
        
        return trainsLiveData;
    }

    public LiveData<List<Train>> searchTrains(String from, String to) {
        MutableLiveData<List<Train>> searchResult = new MutableLiveData<>();
        
        trainsRef.whereEqualTo("from", from)
                .whereEqualTo("to", to)
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<Train> trains = new ArrayList<>();
                    snapshot.getDocuments().forEach(doc -> {
                        Train train = doc.toObject(Train.class);
                        if (train != null) {
                            train.setTrainId(doc.getId());
                            trains.add(train);
                        }
                    });
                    searchResult.setValue(trains);
                })
                .addOnFailureListener(e -> searchResult.setValue(new ArrayList<>()));
        
        return searchResult;
    }
}
