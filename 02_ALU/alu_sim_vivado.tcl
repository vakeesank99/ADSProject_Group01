file mkdir build
cd build

puts "\n========== COMPILING =========="
exec xvlog -sv -f ../src/test/uvm/compile_list.f -L uvm -define SIM_TIMEOUT=50000 2>@1

puts "\n========== ELABORATING =========="
exec xelab alu_tb -relax -L uvm -s top -timescale 1ns/1ps -debug typical -v 2 2>@1

puts "\n========== STARTING SIMULATION =========="

set sim_output [exec xsim top \
    -testplusarg UVM_TESTNAME=alu_test \
    -testplusarg UVM_VERBOSITY=UVM_FULL \
    -runall \
    -wdb alu_dump.wdb 2>@1]

puts $sim_output

puts "\n========== SIMULATION FINISHED =========="