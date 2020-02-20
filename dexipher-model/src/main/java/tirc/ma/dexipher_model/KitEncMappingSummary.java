package tirc.ma.dexipher_model;

import java.util.List;
import java.util.Map;

import tirc.tool.rdbasst.ValueObject;

public class KitEncMappingSummary extends ValueObject{
	private List<KitEncAnalysis> analysisList;
	private Map<Integer, KitEncCandidate> candidateMap;
	
	public List<KitEncAnalysis> getAnalysisList() {
		return analysisList;
	}
	public void setAnalysisList(List<KitEncAnalysis> analysisList) {
		this.analysisList = analysisList;
	}
	public Map<Integer, KitEncCandidate> getCandidateMap() {
		return candidateMap;
	}
	public void setCandidateMap(Map<Integer, KitEncCandidate> candidateMap) {
		this.candidateMap = candidateMap;
	}
	
}
