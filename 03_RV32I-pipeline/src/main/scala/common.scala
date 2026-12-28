// ADS I Class Project
// Pipelined RISC-V Core - Common Definitions
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 01/09/2026 by Tobias Jauch (@tojauch)

/*
Global Definitions and Data Types

Enumerations:
    uopc: ChiselEnum defining micro-operation codes for all supported RV32I instructions:
        R-type instructions 
        I-type instructions
        NOP (no operation, default case)

This enum is used throughout the pipeline:
    Decode stage assigns uop based on instruction fields
    Execute stage maps uop to ALU operations
*/

package core_tile

import chisel3._
import chisel3.util._
import chisel3.experimental.ChiselEnum

// -----------------------------------------
// Global Definitions and Data Types
// -----------------------------------------
object uopc {
  val operation = Enum(20)
    val INVALID = operation(0)
    
    val ADD   = operation(1)
    val SUB   = operation(2)
    val AND   = operation(3)
    val OR    = operation(4)
    val XOR   = operation(5)
    val SLL   = operation(6)
    val SRL   = operation(7)
    val SRA   = operation(8)
    val SLT   = operation(9)
    val SLTU  = operation(10)

    val ADDI  = operation(11)
    val ANDI  = operation(12)
    val ORI   = operation(13)
    val XORI  = operation(14)
    val SLLI  = operation(15)
    val SRLI  = operation(16)
    val SRAI  = operation(17)
    val SLTI  = operation(18)
    val SLTIU = operation(19)
}
//ToDo: Add your implementation according to the specification above here 