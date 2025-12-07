<template>
  <div class="pagination-container">
    <!-- Total records -->
    <div class="total-records">
      Total Records: {{ totalRecords }}
    </div>

    <!-- Pagination controls -->
    <div class="pagination">
      <!-- Prev button -->
      <button
        class="pagination-btn"
        :disabled="currentPage === 1"
        @click="$emit('update:page', currentPage - 1)"
      >
        Prev
      </button>

      <!-- Page numbers -->
      <button
        v-for="page in totalPages"
        :key="page"
        class="pagination-btn"
        :class="{ active: page === currentPage }"
        @click="$emit('update:page', page)"
      >
        {{ page }}
      </button>

      <!-- Next button -->
      <button
        class="pagination-btn"
        :disabled="currentPage === totalPages"
        @click="$emit('update:page', currentPage + 1)"
      >
        Next
      </button>
    </div>
  </div>
</template>

<script setup>
defineProps({
  currentPage: { type: Number, required: true },
  totalPages: { type: Number, required: true },
  totalRecords: { type: Number, required: true }
})

defineEmits(["update:page"])
</script>

<style scoped>
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
}

.total-records {
  font-size: 14px;
  color: #333;
}

.pagination {
  display: flex;
  gap: 8px;
}

.pagination-btn {
  padding: 6px 12px;
  border: 1px solid #ccc;
  background-color: #f8f8f8;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.pagination-btn:hover {
  background-color: #e2e2e2;
}

.pagination-btn:disabled {
  background-color: #ddd;
  cursor: not-allowed;
  opacity: 0.6;
}

.pagination-btn.active {
  background-color: #007bff;
  color: white;
  border-color: #007bff;
  font-weight: bold;
}
</style>
