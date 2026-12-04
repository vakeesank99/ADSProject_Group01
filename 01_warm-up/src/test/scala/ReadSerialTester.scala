// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec


/** 
  *read serial tester
  */
class ReadSerialTester extends AnyFlatSpec with ChiselScalatestTester {

  "ReadSerial" should "work" in {
    test(new ReadSerial).withAnnotations(Seq(WriteVcdAnnotation)) { dut =>

        /*dut.io.rxd.poke(...)
         *dut.clock.step(...)
         *dut.io.valid.expect(...)
         *dut.io.data.expect("b11111111".U) 
         *...
         *TODO: Add your testcases here
         */
         
        // 1) Txn after idle
        dut.io.rxd.poke(1.U)
        dut.clock.step()
        dut.io.rxd.poke(1.U)
        dut.clock.step()

        dut.io.rxd.poke(0.U)
        dut.clock.step()

        val data_idle = "b11111111".U(8.W)

        for (i <- 0 until 8) {
          dut.io.rxd.poke(data_idle(7 - i))
          dut.clock.step()
        }

        dut.io.data.expect("b11111111".U)// Expect data to be same as Txned
        dut.io.valid.expect(true.B) // Expect valid to be true after Txn


        // 2) Back-to-back Txn: 10100010
        dut.io.rxd.poke(0.U)
        dut.clock.step()
        dut.io.valid.expect(false.B) // Expect valid not to be up more than a cycle after Txn

        val data_new = "b10100010".U(8.W)

        for (i <- 0 until 8) {
          dut.io.rxd.poke(data_new(7 - i))
          dut.clock.step()
        }

        dut.io.data.expect("b10100010".U) // Expect data to be same as Txned
        dut.io.valid.expect(true.B) // Expect valid to be true after Txn

        // 3) Reset during transmission
        dut.io.rxd.poke(1.U)
        dut.clock.step()
        dut.io.valid.expect(false.B) // Expect valid not to be up more than a cycle after Txn

        dut.io.rxd.poke(0.U)
        dut.clock.step()
        val data = "b10110010".U(8.W)

        for (i <- 0 until 4) {
          dut.io.rxd.poke(data(7 - i))
          dut.clock.step()
        }

        dut.io.reset_n.poke(1.U)
        dut.clock.step()

        dut.io.valid.expect(false.B)  // Expect valid to be false after reset

        // 4) Transmission after reset
        dut.io.reset_n.poke(0.U)
        dut.io.rxd.poke(1.U)
        dut.clock.step()

        dut.io.rxd.poke(0.U)
        dut.clock.step()

        for (i <- 0 until 8) {
          dut.io.rxd.poke(data(7 - i))
          dut.clock.step()
        }

        dut.io.data.expect("b10110010".U) // Expect data to be same as Txned
        dut.io.valid.expect(true.B) // Expect valid to be true after Txn
        }
    } 
}

