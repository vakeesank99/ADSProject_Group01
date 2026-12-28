// ADS I Class Project
// Pipelined RISC-V Core
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 01/15/2023 by Tobias Jauch (@tojauch)

/*
The goal of this task is to implement a 5-stage pipeline that features a subset of RV32I (all R-type and I-type instructions). 

    Instruction Memory:
        The CPU has an instruction memory (IMem) with 4096 words, each of 32 bits.
        The content of IMem is loaded from a binary file specified during the instantiation of the MultiCycleRV32Icore module.

    CPU Registers:
        The CPU has a program counter (PC) and a register file (regFile) with 32 registers, each holding a 32-bit value.
        Register x0 is hard-wired to zero.

    Microarchitectural Registers / Wires:
        Various signals are defined as either registers or wires depending on whether they need to be used in the same cycle or in a later cycle.

    Processor Stages:
        The FSM of the processor has five stages: fetch, decode, execute, memory, and writeback.
        All stages are active at the same time and process different instructions simultaneously.

        Fetch Stage:
            The instruction is fetched from the instruction memory based on the current value of the program counter (PC).

        Decode Stage:
            Instruction fields such as opcode, rd, funct3, and rs1 are extracted.
            For R-type instructions, additional fields like funct7 and rs2 are extracted.
            Control signals (isADD, isSUB, etc.) are set based on the opcode and funct3 values.
            Operands (operandA and operandB) are determined based on the instruction type.

        Execute Stage:
            Arithmetic and logic operations are performed based on the control signals and operands.
            The result is stored in the aluResult register.

        Memory Stage:
            No memory operations are implemented in this basic CPU.

        Writeback Stage:
            The result of the operation (writeBackData) is written back to the destination register (rd) in the register file.

    Check Result:
        The final result (writeBackData) is output to the io.check_res signal.
        The exception signal is also passed to the wrapper module. It indicates whether an invalid instruction has been encountered.
        In the fetch stage, a default value of 0 is assigned to io.check_res.
*/

package core_tile

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFile
import Assignment02.{ALU, ALUOp}
import uopc._


class PipelinedRV32Icore (BinaryFile: String) extends Module {
  val io = IO(new Bundle {
    val check_res = Output(UInt(32.W)) 
    val exception = Output(Bool())
  })
    val Reg_File = Module(new regFile) 

    val IF_Stage = Module(new IF(BinaryFile))
    val IF_Barrier = Module(new IFBarrier)
    val ID_Stage = Module(new ID)
    val ID_Barrier = Module(new IDBarrier)
    val EX_Stage = Module(new EX)
    val EX_Barrier = Module(new EXBarrier)
    val MEM_Stage = Module(new MEM)
    val MEM_Barrier = Module( new MEMBarrier)
    val WB_Stage = Module(new WB)
    val WB_Barrier = Module( new WBBarrier)
     
    // IF
    IF_Barrier.io.inInstr := IF_Stage.io.instr
    // ID
    ID_Stage.io.instr := IF_Barrier.io.outInstr
    Reg_File.io.req_1 := ID_Stage.io.regFileReq_A
    ID_Stage.io.regFileResp_A := Reg_File.io.resp_1
    Reg_File.io.req_2 := ID_Stage.io.regFileReq_B
    ID_Stage.io.regFileResp_B := Reg_File.io.resp_2    
    ID_Barrier.io.inUOP  := ID_Stage.io.uop
    ID_Barrier.io.inRD := ID_Stage.io.rd
    ID_Barrier.io.inOperandA := ID_Stage.io.operandA
    ID_Barrier.io.inOperandB := ID_Stage.io.operandB
    ID_Barrier.io.inXcptInvalid := ID_Stage.io.XcptInvalid
    // EX
    EX_Stage.io.UOP := ID_Barrier.io.outUOP
    EX_Stage.io.RD := ID_Barrier.io.outRD
    EX_Stage.io.OperandA := ID_Barrier.io.outOperandA
    EX_Stage.io.OperandB := ID_Barrier.io.outOperandB
    EX_Stage.io.XcptInvalid := ID_Barrier.io.outXcptInvalid
    EX_Barrier.io.inAluResult := EX_Stage.io.aluResult
    EX_Barrier.io.inRD := EX_Stage.io.regDest
    EX_Barrier.io.inXcptInvalid := EX_Stage.io.exception
    // MEM
    MEM_Barrier.io.inAluResult  := EX_Barrier.io.outAluResult
    MEM_Barrier.io.inRD := EX_Barrier.io.outRD
    MEM_Barrier.io.inException  := EX_Barrier.io.outXcptInvalid
    //WB
    WB_Stage.io.aluResult := MEM_Barrier.io.outAluResult
    WB_Stage.io.rd := MEM_Barrier.io.outRD
    WB_Stage.io.inexception := MEM_Barrier.io.outException
    Reg_File.io.req_3 := WB_Stage.io.regFileReq
    WB_Barrier.io.inCheckRes := WB_Stage.io.check_res
    WB_Barrier.io.inXcptInvalid := WB_Stage.io.outexception
    // FINAL
    io.check_res := WB_Barrier.io.outCheckRes
    io.exception := WB_Barrier.io.outXcptInvalid
}
