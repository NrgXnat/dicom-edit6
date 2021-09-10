// this anon script defines treatment of MR objects specifically from Siemens.

script_version := "mr_siemens-1.0"

echo format["Script version: {0}", script_version]

(0010,0020) := "SIEMENS"
