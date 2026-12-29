package com.dhina.roomsplit.repository;
import com.dhina.roomsplit.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {
    List<ExpenseSplit> findAllByExpenseIdIn(List<Long> expenseIds);
}