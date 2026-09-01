package com.pl.premier_zone.player;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Column;


@Entity
@Table(name="player_statistics")
public class Player {
    @Id
    @Column(name = "name", unique = true)
    
    
    private String name;

    
    
    private String nation;
    
    private String pos;
    
    private Integer age;
    
    private Integer mp;
    
    private Integer starts;
    
    @Column(name = "goals")
    private Double gls;
    
    @Column(name = "assists")
    private Double asts;
    
    @Column(name = "penkicks")
    private Double pk;
    
    @Column(name = "yellow_cards")
    private Double crdy;
    
    @Column(name = "red_cards")
    private Double crdr;
    
    @Column(name = "expected_gls")
    private Double xg;
    
    @Column(name = "expected_assists_gls")
    private Double xag;
    

    private String team;

    @Lob
    @Column(name = "image_data", columnDefinition = "VARBINARY(MAX)")
    private byte[] imageData;
    
    @Column(name = "password")
        private String password;

    public Player() {
    }

    public Player(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    public String getNation() {
        return nation;
    }

    public void setNation(String nation) {
        this.nation = nation;
    }

    public String getPos() {
        return pos;
    }

    public void setPos(String pos) {
        this.pos = pos;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getMp() {
        return mp;
    }

    public void setMp(Integer mp) {
        this.mp = mp;
    }

    public Integer getStarts() {
        return starts;
    }

    public void setStarts(Integer starts) {
        this.starts = starts;
    }

    public Double getGls() {
        return gls;
    }

    public void setGls(Double gls) {
        this.gls = gls;
    }

    public Double getAsts() {
        return asts;
    }

    public void setAsts(Double asts) {
        this.asts = asts;
    }

    public Double getPk() {
        return pk;
    }

    public void setPk(Double pk) {
        this.pk = pk;
    }

    public Double getCrdy() {
        return crdy;
    }

    public void setCrdy(Double crdy) {
        this.crdy = crdy;
    }

    public Double getCrdr() {
        return crdr;
    }

    public void setCrdr(Double crdr) {
        this.crdr = crdr;
    }

    public Double getXg() {
        return xg;
    }

    public void setXg(Double xg) {
        this.xg = xg;
    }

    public Double getXag() {
        return xag;
    }

    public void setXag(Double xag) {
        this.xag = xag;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }
    public byte[] getImageData() {
    return imageData;
}

public void setImageData(byte[] imageData) {
    this.imageData = imageData;
}

    public String getPassword() {
    return password;
}

public void setPassword(String password) {
    this.password = password;
}
}
