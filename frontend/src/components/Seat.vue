<template>
    <div
        class="seat"
        :class="{ 
            'seat-selected': isSelected,
            'seat-booked': booked && !yourSeat,
            'seat-locked': locked,
            'seat-display-only': displayOnly,
            'seat-your': yourSeat
        }"
        @click="toggleSelection"
    >
        <!-- Seat content like seat number or other details -->
        {{ seatNumber }}
    </div>
</template>

<script lang="ts">
import { defineComponent, ref } from 'vue';

export default defineComponent({
    props: {
        seatNumber: {
            type: String,
            required: true,
        },
        isSelected: {
            type: Boolean,
            default: false,
        },
        booked: {
            type: Boolean,
            default: false,
        },
        locked: {
            type: Boolean,
            default: false,
        },
        yourSeat: {
            type: Boolean,
            default: false,
        },
        displayOnly: {
            type: Boolean,
            default: false
        }
    },
    setup(props) {
        const isSelected = ref(props.isSelected);

        function toggleSelection() {
            if (props.booked || props.locked || props.displayOnly) return; // prevent toggling if booked
            isSelected.value = !isSelected.value;
        }

        return {
            isSelected,
            toggleSelection,
        };
    },
});
</script>

<style scoped>
    .seat {
        width: 65%;
        height: 50px;
        border: 1px solid #ccc;
        border-radius: 5px;
        display: inline-flex;
        justify-content: center;
        align-items: center;
        cursor: pointer;
        margin: 5px;
    }

    .seat-available {
        background-color: white;
    }

    .seat-selected {
        background-color: greenyellow;
        color: #2f353b;
        border-color: greenyellow;
    }

    .seat-booked {
        background-color: #ccc;
        color: #666;
        cursor: not-allowed;
    }

    .seat-locked {
        background-color: #2f353b;
        color: white;
        cursor: not-allowed;
    }

    .seat-display-only {
        cursor: not-allowed;
    }

    .seat-your {
        background-color: greenyellow;
        color: #2f353b;
        border-color: greenyellow;
    }
</style>
