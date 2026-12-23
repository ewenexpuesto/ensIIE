FSNAME="ENSIIE"
MNT_DIR="/mnt/ensiie"
DISK_DIR="/mnt/dev"
MGSNID="10.0.2.15@tcp"

function format_lustre() {
    mkdir -p $DISK_DIR

    dd if=/dev/zero of=$DISK_DIR/mdt0.img bs=1M count=300 status=none
    dd if=/dev/zero of=$DISK_DIR/mdt1.img bs=1M count=300 status=none
    for i in {0..3}; do
        dd if=/dev/zero of=$DISK_DIR/ost${i}.img bs=1M count=400 status=none
    done

    losetup /dev/loop0 $DISK_DIR/mdt0.img
    losetup /dev/loop1 $DISK_DIR/mdt1.img
    losetup /dev/loop2 $DISK_DIR/ost0.img
    losetup /dev/loop3 $DISK_DIR/ost1.img
    losetup /dev/loop4 $DISK_DIR/ost2.img
    losetup /dev/loop5 $DISK_DIR/ost3.img

    # Formatage MDT0 avec ACL
    mkfs.lustre --fsname=$FSNAME --mgs --mdt --index=0 --mountfsoption="user_xattr,acl" /dev/loop0
    
    # Formatage MDT1 avec ACL
    mkfs.lustre --fsname=$FSNAME --mgsnode="$MGSNID" --mdt --index=1 --mountfsoption="user_xattr,acl" /dev/loop1

    # Formatage OST[0-3]
    for i in {0..3}; do
        # On décale l'index du loop (+2) par rapport à l'OST
        LOOP_IDX=$((i + 2))
        mkfs.lustre --fsname=$FSNAME --mgsnode="$MGSNID" --ost --index=${i} /dev/loop${LOOP_IDX}
    done
}

function start_lustre() {
    mkdir -p /mnt/mdt0 /mnt/mdt1
    mkdir -p /mnt/ost0 /mnt/ost1 /mnt/ost2 /mnt/ost3
    mkdir -p $MNT_DIR

    mount -t lustre /dev/loop0 /mnt/mdt0
    mount -t lustre /dev/loop1 /mnt/mdt1
    for i in {0..3}; do
        LOOP_IDX=$((i + 2))
        mount -t lustre /dev/loop${LOOP_IDX} /mnt/ost${i}
    done

    mount -t lustre ${MGSNID}:/${FSNAME} $MNT_DIR

    lctl pool_new ${FSNAME}.full
    lctl pool_new ${FSNAME}.even
    lctl pool_new ${FSNAME}.odd
    
    lctl pool_add ${FSNAME}.full ${FSNAME}-OST0000 ${FSNAME}-OST0001 ${FSNAME}-OST0002 ${FSNAME}-OST0003
    lctl pool_add ${FSNAME}.even ${FSNAME}-OST0000 ${FSNAME}-OST0002
    lctl pool_add ${FSNAME}.odd  ${FSNAME}-OST0001 ${FSNAME}-OST0003

    lctl set_param lod.${FSNAME}-MDT*-mdtlov.dom_stripesize=4M

    lfs setstripe -S 2M -c -1 $MNT_DIR
}

function stop_lustre() {
    umount $MNT_DIR 2>/dev/null
    for i in {0..3}; do umount /mnt/ost${i} 2>/dev/null; done
    umount /mnt/mdt1 2>/dev/null
    umount /mnt/mdt0 2>/dev/null
}

function clean_lustre() {
    stop_lustre
    
    for i in {0..5}; do losetup -d /dev/loop${i} 2>/dev/null; done
    
    rm -rf $DISK_DIR
    rm -rf /mnt/mdt* /mnt/ost* $MNT_DIR
}

function test_lustre() {
    cd $MNT_DIR

    echo "[TEST 1] Configuration par défaut :"
    lfs getstripe -d $MNT_DIR

    echo -e "\n[TEST 2] Configuration des Pools :"
    lfs pool_list $FSNAME
    lfs pool_list ${FSNAME}.full
    lfs pool_list ${FSNAME}.even
    lfs pool_list ${FSNAME}.odd

    echo -e "\n[TEST 3] Création des fichiers..."
    
    echo "-> file1 (Defaults)"
    dd if=/dev/zero of=file1 bs=1M count=32 status=none
    lfs getstripe file1

    echo -e "\n-> file2 (PFL progressif)"
    lfs setstripe -E 4M -c 1 -E 10M -c 2 -E EOF -c 4 file2
    dd if=/dev/zero of=file2 bs=1M count=32 status=none
    lfs getstripe file2

    echo -e "\n-> file3 (PFL avec Pools)"
    lfs setstripe -E 6M -c 2 -p even -E 12M -c 2 -p odd -E EOF -c 4 -p full file3
    dd if=/dev/zero of=file3 bs=1M count=32 status=none
    lfs getstripe file3

    echo -e "\n-> file4 (DoM 4MB puis Stripe 4)"
    lfs setstripe -E 4M -L mdt -E EOF -c 4 file4
    dd if=/dev/zero of=file4 bs=1M count=32 status=none
    lfs getstripe file4

    echo -e "\n[TEST 4] Test de dossier strippé :"
    lfs mkdir -c 2 sdir
    cd sdir
    touch file1 file2
    
    echo "-> Layout de sdir :"
    lfs getdirstripe .
    
    echo -e "\n-> Layout des fichiers file1 et file2 :"
    lfs getstripe file1 file2
    
    cd ..
}

if [ "$1" == "format" ]; then
    format_lustre
elif [ "$1" == "start" ]; then
    start_lustre
elif [ "$1" == "stop" ]; then
    stop_lustre
elif [ "$1" == "clean" ]; then
    clean_lustre
elif [ "$1" == "test" ]; then
    test_lustre
else
    echo "Usage: $0 {format|start|stop|test|clean}"
    exit 1
fi
exit 0